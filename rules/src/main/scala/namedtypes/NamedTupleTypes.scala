package namedtypes

import scalafix.v1._

import scala.meta._

private[namedtypes] object NamedTupleTypes {

  final case class NamedTupleInfo(
      labels: List[String],
      values: Option[List[SemanticType]]
  )

  val NamedTupleSymbol: Symbol = Symbol("scala/NamedTuple.NamedTuple#")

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
      case other =>
        SemanticTypes.typeOfTerm(other).flatMap(namedTupleInfo)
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

  def fieldType(
      info: NamedTupleInfo,
      label: String
  ): Option[SemanticType] = {
    val index = info.labels.indexOf(label)
    if (index < 0) None
    else info.values.flatMap(_.lift(index))
  }
}
