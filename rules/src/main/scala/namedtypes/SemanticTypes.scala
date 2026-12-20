package namedtypes

import scalafix.v1._

import scala.meta._

private[namedtypes] object SemanticTypes {

  def parameterLists(
      info: SymbolInformation
  ): Option[List[List[SymbolInformation]]] =
    info.signature match {
      case MethodSignature(/*typeParameters*/ _, parameterLists, /*returnType*/ _) => Some(parameterLists)
      case ClassSignature(/*typeParameters*/ _, /*parents*/ _, /*self*/ _, declarations) =>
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
              case MethodSignature(/*typeParameters*/ _, parameterLists, /*returnType*/ _) => Some(parameterLists)
              case _                                     => None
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
      case ValueSignature(tpe)                 => Some(tpe)
      case MethodSignature(/*typeParameters*/ _, /*parameterLists*/ _, returnType)   => Some(returnType)
      case _                                   => None
    }

  def typeOfTerm(
      term: Term
  )(implicit doc: SemanticDocument): Option[SemanticType] =
    term match {
      case Term.Annotate(inner, _)         => typeOfTerm(term = inner)
      case Term.Block(List(inner: Term))   => typeOfTerm(term = inner)
      case Term.Tuple(args) =>
        val types = args.map(typeOfTerm)
        if (types.forall(_.isDefined))
          Some(
            TypeRef(
              prefix = NoType,
              symbol = Symbol(sym = "scala/Tuple" + args.size + "#"),
              typeArguments = types.flatten
            )
          )
        else None
      case applied: Term.Apply =>
        val callee = stripApply(term = applied)
        callee.symbol.info.flatMap { info =>
          info.signature match {
            case _: MethodSignature => signatureType(info)
            case _ =>
              signatureType(info).flatMap {
                case TypeRef(/*prefix*/ _, symbol, typeArguments)
                    if symbol.value.startsWith("scala/Function") &&
                      typeArguments.nonEmpty =>
                  Some(typeArguments.last)
                case _ => None
              }
          }
        }
      case Term.New(init) =>
        val symbol = init.tpe.symbol
        if (symbol.isNone) None
        else Some(TypeRef(prefix = NoType, symbol = symbol, typeArguments = Nil))
      case other =>
        other.symbol.info.flatMap(signatureType)
    }

  def stripApply(term: Term): Term =
    term match {
      case Term.Apply(fun, _)       => stripApply(term = fun)
      case Term.ApplyType(fun, _)   => stripApply(term = fun)
      case other                    => other
    }
}
