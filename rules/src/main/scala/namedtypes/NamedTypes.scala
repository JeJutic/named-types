package namedtypes

import metaconfig.Configured
import scalafix.v1._

import scala.meta._

final class NamedTypes(config: NamedTypes.Config)
    extends SemanticRule("NamedTypes") {

  def this() = this(NamedTypes.Config.default)

  override def withConfiguration(config: Configuration): Configured[Rule] =
    config.conf
      .getOrElse("NamedTypes")(default = this.config)
      .map(config => new NamedTypes(config))

  override def fix(implicit doc: SemanticDocument): Patch = {
    val edits: List[PatchEdits.Edit] =
      doc.tree.collect {
        case t: Term.Apply if isOutermostApply(apply = t) => processApply(apply = t)
        case t: Term.New                           => processInit(t.init)
        case v: Defn.Val => processDefinition(declaredType = v.decltpe, patterns = v.pats, rhs = v.rhs)
        case v: Defn.Var => processDefinition(declaredType = v.decltpe, patterns = v.pats, rhs = v.body)
        case d: Defn.Def => processDefinition(declaredType = d.decltpe, patterns = Nil, rhs = d.body)
        case a: Term.Ascribe => processAscription(ascription = a)
      }.flatten

    PatchEdits.deduplicate(edits).asPatch
  }

  private def processApply(
      apply: Term.Apply
  )(implicit doc: SemanticDocument): List[PatchEdits.Edit] = {
    val (callee, clauses) = flattenApply(apply)
    val symbol = callee.symbol
    if (isSymbolicCallee(callee) || isIgnoredPackage(symbol)) Nil
    else {
      symbol.info match {
        case Some(info) if !info.isJava && !isIgnoredMacro(info) =>
          (for {
            lists <- SemanticTypes.parameterLists(info)
            effective <-
              effectiveParameterLists(callee, method = symbol, lists = lists, clauseCount = clauses.size)
          } yield processClauses(clauses, parameterLists = effective)).getOrElse(Nil)
        case _ => Nil
      }
    }
  }

  private def processInit(
      init: Init
  )(implicit doc: SemanticDocument): List[PatchEdits.Edit] = {
    val symbol = init.name.symbol
    val infoOpt = symbol.info.orElse(init.symbol.info)
    if (isIgnoredPackage(symbol)) Nil
    else {
      infoOpt match {
        case Some(info) if !info.isJava && !isIgnoredMacro(info) =>
          val clauses = init.argClauses.toList
          SemanticTypes.parameterLists(info).flatMap { lists =>
            effectiveParameterLists(callee = init.name, method = info.symbol, lists = lists, clauseCount = clauses.size)
              .map(effective => processClauses(clauses, parameterLists = effective))
          }.getOrElse(Nil)
        case _ => Nil
      }
    }
  }

  private def processClauses(
      clauses: List[Term.ArgClause],
      parameterLists: List[List[SymbolInformation]]
  )(implicit doc: SemanticDocument): List[PatchEdits.Edit] =
    clauses.zip(parameterLists).flatMap { case (clause, params) =>
      processClause(clause, params)
    }

  private final case class ArgumentEntry(
      argument: Term,
      parameter: SymbolInformation
  )

  private def processClause(
      clause: Term.ArgClause,
      params: List[SymbolInformation]
  )(implicit doc: SemanticDocument): List[PatchEdits.Edit] = {
    val args = clause.values
    val repeatedIndex = params.lastIndexWhere(isRepeatedParam)

    if (repeatedIndex >= 0 || args.size > params.size) Nil
    else if (isSoleLambdaOrBlockArgument(args)) Nil
    else {
      val namedSlots = args.collect {
        case Term.Assign(Term.Name(name), _) => name
      }.toSet
      var cursor = 0
      val mapped = args.map {
        case Term.Assign(Term.Name(name), _) =>
          params.find(_.displayName == name)
        case _ =>
          while (
            cursor < params.size &&
            namedSlots.contains(params(cursor).displayName)
          ) cursor += 1
          val parameter = params.lift(cursor)
          cursor += 1
          parameter
      }
      val entries = args.zip(mapped).flatMap {
        case (argument, Some(param)) => Some(ArgumentEntry(argument, parameter = param))
        case _                       => None
      }

      if (entries.size != args.size) Nil
      else {
        val firstForced = entries.indexWhere(entry =>
          isNamedArgument(entry.argument) || needsOuterName(entry)
        )

        val outerEdits =
          if (firstForced < 0) Nil
          else {
            val forced = entries.zipWithIndex.collect {
              case (entry, index)
                  if index >= firstForced && !isNamedArgument(entry.argument) =>
                entry
            }
            if (
              forced
                .map(_.parameter.displayName)
                .exists(name => !isUsableSlot(name))
            ) Nil
            else
              forced.map { entry =>
                PatchEdits.editAt(
                  tree = entry.argument,
                  text = renderName(name = entry.parameter.displayName) + " = "
                )
              }
          }

        val innerEdits = entries.flatMap { entry =>
          SemanticTypes.parameterType(entry.parameter)
            .flatMap(NamedTupleTypes.namedTupleInfo)
            .toList
            .flatMap(info =>
              labelTuple(expression = splitNamedArgument(entry.argument)._1, info = info)
            )
        }

        outerEdits ++ innerEdits
      }
    }
  }

  private def isNamedArgument(argument: Term): Boolean =
    argument match {
      case Term.Assign(Term.Name(_), _) => true
      case _                            => false
    }

  private def isSoleLambdaOrBlockArgument(args: List[Term]): Boolean =
    args match {
      case List(argument) => isLambdaOrBlock(argument)
      case _              => false
    }

  private def isLambdaOrBlock(argument: Term): Boolean =
    argument match {
      case _: Term.Function               => true
      case _: Term.Block                  => true
      case Term.Ascribe(inner, _)         => isLambdaOrBlock(argument = inner)
      case Term.Annotate(inner, _)        => isLambdaOrBlock(argument = inner)
      case _                              => false
    }

  private def needsOuterName(entry: ArgumentEntry): Boolean = {
    val slot = entry.parameter.displayName
    isUsableSlot(name = slot) &&
    !config.ignored.argumentNames.contains(slot) &&
    !argumentName(entry.argument).contains(slot) &&
    !isMappedArgument(argument = entry.argument, slot = slot)
  }

  private def isMappedArgument(argument: Term, slot: String): Boolean =
    config.map match {
      case MapMode.Deny => false
      case _ =>
        argument match {
          case apply: Term.Apply =>
            apply.argClause.values match {
              case List(value) if isAllowedMapCallee(callee = apply.fun) =>
                argumentName(argument = splitNamedArgument(argument = value)._1)
                  .contains(slot)
              case _ => false
            }
          case _ => false
        }
    }

  private def isAllowedMapCallee(callee: Term): Boolean = {
    val base = callee match {
      case Term.ApplyType(inner, _) => inner
      case other                    => other
    }
    config.map match {
      case MapMode.Deny => false
      case MapMode.SimpleNameOnly =>
        base match {
          case _: Term.Name => !isSymbolicCallee(callee = base)
          case _            => false
        }
      case MapMode.Allow =>
        base match {
          case _: Term.Name   => !isSymbolicCallee(callee = base)
          case _: Term.Select => !isSymbolicCallee(callee = base)
          case _              => false
        }
    }
  }

  private def processDefinition(
      declaredType: Option[Type],
      patterns: List[Pat],
      rhs: Term
  )(implicit doc: SemanticDocument): List[PatchEdits.Edit] =
    if (patterns.exists(pattern => !pattern.is[Pat.Var])) Nil
    else
      declaredType match {
        case Some(tpe) =>
          NamedTupleTypes
            .namedTupleFromTypeTree(tpe)
            .toList
            .flatMap(info => labelTuple(expression = rhs, info = info))
        case None => Nil
      }

  private def processAscription(
      ascription: Term.Ascribe
  )(implicit doc: SemanticDocument): List[PatchEdits.Edit] =
    NamedTupleTypes.namedTupleFromTypeTree(ascription.tpe)
      .toList
      .flatMap(info => labelTuple(expression = ascription.expr, info = info))

  private def labelTuple(
      expression: Term,
      info: NamedTupleTypes.NamedTupleInfo
  )(implicit doc: SemanticDocument): List[PatchEdits.Edit] =
    unwrapTuple(expression) match {
      case Some(tuple) =>
        val elements = tuple.args
        val alreadyLabelled = elements.exists(_.is[Term.Assign])
        if (
          elements.isEmpty ||
          alreadyLabelled ||
          info.labels.size != elements.size
        ) Nil
        else {
          val needsLabel =
            elements.zip(info.labels).exists { case (element, label) =>
              argumentName(argument = element) != Some(label)
            }
          val labelEdits =
            if (needsLabel)
              elements.zip(info.labels).map { case (element, label) =>
                PatchEdits.editAt(tree = element, text = renderName(name = label) + " = ")
              }
            else Nil

          val nestedEdits = info.values match {
            case Some(valueTypes) if valueTypes.size == elements.size =>
              elements.zip(valueTypes).flatMap { case (element, valueType) =>
                NamedTupleTypes.namedTupleInfo(tpe = valueType)
                  .toList
                  .flatMap(nested => labelTuple(expression = element, info = nested))
              }
            case _ => Nil
          }

          labelEdits ++ nestedEdits
        }
      case None => Nil
    }

  private def effectiveParameterLists(
      callee: Tree,
      method: Symbol,
      lists: List[List[SymbolInformation]],
      clauseCount: Int
  )(implicit doc: SemanticDocument): Option[List[List[SymbolInformation]]] = {
    val trimmedCount = lists.reverse
      .dropWhile(_.forall(isImplicitParam))
      .size

    val offset =
      if (isExtensionReceiverCall(callee, method)) 1
      else if (clauseCount < trimmedCount) trimmedCount - clauseCount
      else 0

    val effective = lists.drop(offset)
    if (effective.size >= clauseCount) Some(effective) else None
  }

  private def isExtensionReceiverCall(
      callee: Tree,
      method: Symbol
  )(implicit doc: SemanticDocument): Boolean =
    callee match {
      case Term.Select(qualifier, _) =>
        val ownerIsObject =
          method.owner.info.exists(info => info.isObject || info.isPackageObject)
        ownerIsObject && qualifier.symbol != method.owner
      case _ => false
    }

  private def isImplicitParam(parameter: SymbolInformation): Boolean =
    parameter.isImplicit || parameter.isGiven

  private def isRepeatedParam(parameter: SymbolInformation): Boolean =
    parameter.signature match {
      case ValueSignature(RepeatedType(/*tpe*/ _)) => true
      case _                               => false
    }

  private def flattenApply(
      apply: Term.Apply
  ): (Term, List[Term.ArgClause]) = {
    def loop(
        fun: Term,
        accumulated: List[Term.ArgClause]
    ): (Term, List[Term.ArgClause]) =
      fun match {
        case inner: Term.Apply =>
          loop(inner.fun, accumulated = inner.argClause :: accumulated)
        case typed: Term.ApplyType => loop(typed.fun, accumulated)
        case other                 => (other, accumulated)
      }

    loop(apply.fun, accumulated = List(apply.argClause))
  }

  private def isOutermostApply(apply: Term.Apply): Boolean =
    apply.parent match {
      case Some(/*value*/ _: Term.Apply) => false
      case _                   => true
    }

  private def isSymbolicCallee(callee: Term): Boolean = {
    val name = callee match {
      case Term.Name(value)                 => Some(value)
      case Term.Select(_, Term.Name(value)) => Some(value)
      case _                                => None
    }
    name.exists { value =>
      !value.headOption.exists(char => char.isLetter || char == '_')
    }
  }

  private def splitNamedArgument(argument: Term): (Term, Boolean) =
    argument match {
      case Term.Assign(Term.Name(_), value) => (value, true)
      case other                            => (other, false)
    }

  private def argumentName(argument: Term): Option[String] =
    argument match {
      case Term.Name(value)                 => Some(value)
      case Term.Select(_, Term.Name(value)) => Some(value)
      case Term.Assign(Term.Name(value), _) => Some(value)
      case Term.Ascribe(inner, _)           => argumentName(argument = inner)
      case Term.Annotate(inner, _)          => argumentName(argument = inner)
      case _                                => None
    }

  private def unwrapTuple(expression: Term): Option[Term.Tuple] =
    expression match {
      case tuple: Term.Tuple             => Some(tuple)
      case Term.Ascribe(inner, _)        => unwrapTuple(expression = inner)
      case Term.Annotate(inner, _)       => unwrapTuple(expression = inner)
      case Term.Block(List(inner: Term)) => unwrapTuple(expression = inner)
      case _                             => None
    }

  private def isIgnoredMacro(info: SymbolInformation): Boolean =
    config.ignored.macroCalls == MacroCallsMode.All && info.isMacro

  private def isIgnoredPackage(symbol: Symbol): Boolean =
    packageOf(symbol).exists { pkg =>
      config.ignored.packages.exists { configured =>
        val prefix = configured.stripSuffix(".")
        prefix.nonEmpty && (pkg == prefix || pkg.startsWith(prefix + "."))
      }
    }

  private def packageOf(symbol: Symbol): Option[String] = {
    val value = symbol.value
    val separator = value.lastIndexOf('/')
    if (separator <= 0) None
    else Some(value.substring(0, separator).replace('/', '.'))
  }

  private def renderName(name: String): String =
    if (name.matches("[A-Za-z_][A-Za-z0-9_]*")) name
    else "`" + name + "`"

  private def isUsableSlot(name: String): Boolean =
    name.nonEmpty &&
      name != "_" &&
      !name.contains("$") &&
      !name.startsWith("<")
}

object NamedTypes {
  final case class Config(
      ignored: Ignored = Ignored(),
      map: MapMode = MapMode.SimpleNameOnly
  )

  object Config {
    val default: Config = Config()

    implicit val surface: metaconfig.generic.Surface[Config] =
      metaconfig.generic.deriveSurface[Config]

    implicit val decoder: metaconfig.ConfDecoder[Config] =
      metaconfig.generic.deriveDecoder(default)
  }

  final case class Ignored(
      packages: List[String] = List("scala"),
      argumentNames: List[String] = List("value"),
      macroCalls: MacroCallsMode = MacroCallsMode.None
  )

  object Ignored {
    val default: Ignored = Ignored()

    implicit val surface: metaconfig.generic.Surface[Ignored] =
      metaconfig.generic.deriveSurface[Ignored]

    implicit val decoder: metaconfig.ConfDecoder[Ignored] =
      metaconfig.generic.deriveDecoder(default)
  }
}
