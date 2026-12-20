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
          case ClassSignature(/*typeParameters*/ _, /*parents*/ _, /*self*/ _, declarations) =>
            val candidates = declarations
              .filter(declaration =>
                declaration.displayName == "apply" && declaration.isMethod
              )
              .flatMap { apply =>
                apply.signature match {
                  case MethodSignature(/*typeParameters*/ _, parameterLists, returnType) =>
                    returnType match {
                      case TypeRef(/*prefix*/ _, symbol, /*typeArguments*/ _)
                          if symbol.info.exists(_.isCase) =>
                        parameterLists.headOption.map { parameters =>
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
