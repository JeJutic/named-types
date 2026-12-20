package namedtypes

import fullname.FullName
import scalafix.v1._

import scala.collection.mutable
import scala.meta._

private[namedtypes] object Support {

  final case class NamedTupleInfo(
      labels: List[String],
      values: Option[List[SemanticType]]
  )

  @FullName
  final case class Edit(offset: Int, patch: Patch)

  val NamedTupleSymbol: Symbol = Symbol("scala/NamedTuple.NamedTuple#")

  def editAt(tree: Tree, text: String): Edit =
    Edit(tree.pos.start, Patch.addLeft(tree, text))

  def deduplicate(edits: List[Edit]): List[Edit] = {
    val seen = mutable.HashSet.empty[Int]
    edits.filter(edit => seen.add(edit.offset))
  }

  def renderName(name: String): String =
    if (name.matches("[A-Za-z_][A-Za-z0-9_]*")) name
    else "`" + name + "`"

  def isUsableSlot(name: String): Boolean =
    name.nonEmpty &&
      name != "_" &&
      !name.contains("$") &&
      !name.startsWith("<")

  def parameterLists(
      info: SymbolInformation
  ): Option[List[List[SymbolInformation]]] =
    info.signature match {
      case signature: MethodSignature => Some(signature.parameterLists)
      case signature: ClassSignature =>
        val declarations = signature.declarations
        val applyMethod =
          if (info.isObject || info.isPackageObject)
            declarations.find(declaration =>
              declaration.displayName == "apply" && declaration.isMethod
            )
          else None
        val primaryConstructor =
          declarations.find(declaration =>
            declaration.isConstructor && declaration.isPrimary
          )
        applyMethod
          .orElse(primaryConstructor)
          .flatMap { declaration =>
            declaration.signature match {
              case method: MethodSignature => Some(method.parameterLists)
              case _                       => None
            }
          }
      case _ => None
    }

  def parameterType(
      parameter: SymbolInformation
  ): Option[SemanticType] =
    parameter.signature match {
      case ValueSignature(tpe) => Some(tpe)
      case _                   => None
    }

  def signatureType(info: SymbolInformation): Option[SemanticType] =
    info.signature match {
      case ValueSignature(tpe)         => Some(tpe)
      case method: MethodSignature     => Some(method.returnType)
      case _                           => None
    }

  def typeOfTerm(
      term: Term
  )(implicit doc: SemanticDocument): Option[SemanticType] =
    term match {
      case Term.Annotate(inner, _)         => typeOfTerm(inner)
      case Term.Block(List(inner: Term))   => typeOfTerm(inner)
      case Term.Tuple(args) =>
        val types = args.map(typeOfTerm)
        if (types.forall(_.isDefined))
          Some(
            TypeRef(
              NoType,
              Symbol("scala/Tuple" + args.size + "#"),
              types.flatten
            )
          )
        else None
      case applied: Term.Apply =>
        val callee = stripApply(applied)
        callee.symbol.info.flatMap { info =>
          info.signature match {
            case _: MethodSignature => signatureType(info)
            case _ =>
              signatureType(info).flatMap {
                case TypeRef(_, symbol, arguments)
                    if symbol.value.startsWith("scala/Function") &&
                      arguments.nonEmpty =>
                  Some(arguments.last)
                case _ => None
              }
          }
        }
      case Term.New(init) =>
        val symbol = init.tpe.symbol
        if (symbol.isNone) None
        else Some(TypeRef(NoType, symbol, Nil))
      case other =>
        other.symbol.info.flatMap(signatureType)
    }

  def stripApply(term: Term): Term =
    term match {
      case Term.Apply(fun, _)       => stripApply(fun)
      case Term.ApplyType(fun, _)   => stripApply(fun)
      case other                    => other
    }

  def namedTupleOfTerm(
      term: Term
  )(implicit doc: SemanticDocument): Option[NamedTupleInfo] =
    term match {
      case Term.Tuple(arguments)
          if arguments.nonEmpty &&
            arguments.forall(_.is[Term.Assign]) =>
        val labels =
          arguments.collect { case Term.Assign(Term.Name(name), _) => name }
        if (labels.size == arguments.size) Some(NamedTupleInfo(labels, None))
        else None
      case Term.Ascribe(_, tpe)          => namedTupleFromTypeTree(tpe)
      case Term.Annotate(inner, _)       => namedTupleOfTerm(inner)
      case Term.Block(List(inner: Term)) => namedTupleOfTerm(inner)
      case other => typeOfTerm(other).flatMap(namedTupleInfo)
    }

  def namedTupleInfo(
      tpe: SemanticType
  )(implicit doc: SemanticDocument): Option[NamedTupleInfo] = {
    def loop(current: SemanticType, depth: Int): Option[NamedTupleInfo] =
      if (depth > 8) None
      else
        current match {
          case ByNameType(inner)           => loop(inner, depth + 1)
          case RepeatedType(inner)         => loop(inner, depth + 1)
          case AnnotatedType(_, inner)     => loop(inner, depth + 1)
          case TypeRef(_, symbol, labels :: values :: Nil)
              if symbol == NamedTupleSymbol =>
            for {
              labelTypes <- tupleElements(labels)
              valueTypes <- tupleElements(values)
              labels <- stringLabels(labelTypes)
            } yield NamedTupleInfo(labels, Some(valueTypes))
          case TypeRef(_, symbol, Nil) =>
            symbol.info.flatMap { info =>
              info.signature match {
                case signature: TypeSignature =>
                  loop(signature.lowerBound, depth + 1)
                    .orElse(loop(signature.upperBound, depth + 1))
                case _ => None
              }
            }
          case _ => None
        }

    loop(tpe, 0)
  }

  def namedTupleFromTypeTree(
      tpe: Type
  )(implicit doc: SemanticDocument): Option[NamedTupleInfo] =
    tpe match {
      case tuple: Type.Tuple
          if tuple.args.nonEmpty && tuple.args.forall(_.is[Type.Assign]) =>
        Some(
          NamedTupleInfo(
            tuple.args.collect { case Type.Assign(name, _) => name.value },
            None
          )
        )
      case _ =>
        tpe.symbol.info.flatMap { info =>
          info.signature match {
            case signature: TypeSignature =>
              namedTupleInfo(signature.lowerBound)
                .orElse(namedTupleInfo(signature.upperBound))
            case _ => None
          }
        }
    }

  private def tupleElements(
      tpe: SemanticType
  ): Option[List[SemanticType]] =
    tpe match {
      case TypeRef(_, symbol, arguments) if isTupleSymbol(symbol) =>
        Some(arguments)
      case _ => None
    }

  private def isTupleSymbol(symbol: Symbol): Boolean = {
    val value = symbol.value
    value == "scala/TupleXXL#" ||
    (value.startsWith("scala/Tuple") &&
      value.endsWith("#") &&
      value
        .drop("scala/Tuple".length)
        .dropRight(1)
        .nonEmpty &&
      value
        .drop("scala/Tuple".length)
        .dropRight(1)
        .forall(_.isDigit))
  }

  private def stringLabels(
      types: List[SemanticType]
  ): Option[List[String]] = {
    val labels = types.map {
      case ConstantType(StringConstant(value)) => Some(value)
      case _                                   => None
    }
    if (labels.forall(_.isDefined)) Some(labels.flatten) else None
  }

  final case class Field(name: String, tpe: Option[SemanticType])

  def extractorFields(
      fun: Term
  )(implicit doc: SemanticDocument): Option[List[Field]] =
    fun.symbol.info.flatMap { info =>
      if (!info.isObject && !info.isPackageObject) None
      else
        info.signature match {
          case signature: ClassSignature =>
            val candidates = signature.declarations
              .filter(declaration =>
                declaration.displayName == "apply" && declaration.isMethod
              )
              .flatMap { apply =>
                apply.signature match {
                  case method: MethodSignature =>
                    method.returnType match {
                      case TypeRef(_, target, _)
                          if target.info.exists(_.isCase) =>
                        method.parameterLists.headOption.map { parameters =>
                          parameters.map(parameter =>
                            Field(
                              parameter.displayName,
                              parameterType(parameter)
                            )
                          )
                        }
                      case _ => None
                    }
                  case _ => None
                }
              }
            candidates.headOption
          case _ => None
        }
    }

  def fieldType(
      info: NamedTupleInfo,
      label: String
  ): Option[SemanticType] = {
    val index = info.labels.indexOf(label)
    if (index < 0) None
    else info.values.flatMap(_.lift(index))
  }
}
