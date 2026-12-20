package namedtypes

import scalafix.v1._

import scala.meta._

private[namedtypes] object ExtractorFields {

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
                      case TypeRef(/*prefix*/ _, symbol, /*typeArguments*/ _)
                          if symbol.info.exists(_.isCase) =>
                        method.parameterLists.headOption.map { parameters =>
                          parameters.map(parameter =>
                            Field(
                              name = parameter.displayName,
                              tpe = SemanticTypes.parameterType(parameter)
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
}
