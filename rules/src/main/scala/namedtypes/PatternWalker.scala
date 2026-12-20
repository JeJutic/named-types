package namedtypes

import jejutic.injective.NonInjective
import scalafix.v1._

import scala.meta._

private[namedtypes] final class PatternWalker(
    variableHandler: PatternWalker.VariableHandler,
    wildcardHandler: PatternWalker.WildcardHandler
)(implicit doc: SemanticDocument) {

  def walkTree(tree: Tree): Unit =
    tree match {
      case Term.Match(expression, cases) =>
        val expected = NamedTupleTypes.namedTupleOfTerm(term = expression)
        cases.foreach(caseClause =>
          walk(pattern = caseClause.pat, field = None, expected = expected)
        )

      case Term.PartialFunction(cases) =>
        cases.foreach(caseClause => walk(pattern = caseClause.pat, field = None, expected = None))

      case Term.Try(_, catchCases, _) =>
        catchCases.foreach(caseClause =>
          walk(pattern = caseClause.pat, field = None, expected = None)
        )

      case definition: Defn.Val =>
        val expected = NamedTupleTypes.namedTupleOfTerm(term = definition.rhs)
        definition.pats.foreach(pattern =>
          walk(pattern, field = None, expected = expected)
        )

      case definition: Defn.Var =>
        val expected = NamedTupleTypes.namedTupleOfTerm(term = definition.body)
        definition.pats.foreach(pattern =>
          walk(pattern, field = None, expected = expected)
        )

      case Enumerator.Generator(pattern, rhs) =>
        walk(pattern, field = None, expected = NamedTupleTypes.namedTupleOfTerm(term = rhs))

      case Enumerator.CaseGenerator(pattern, rhs) =>
        walk(pattern, field = None, expected = NamedTupleTypes.namedTupleOfTerm(term = rhs))

      case Enumerator.Val(pattern, rhs) =>
        walk(pattern, field = None, expected = NamedTupleTypes.namedTupleOfTerm(term = rhs))

      case _ => ()
    }

  private def walk(
      pattern: Pat,
      field: Option[String],
      expected: Option[NamedTupleTypes.NamedTupleInfo]
  ): Unit =
    pattern match {
      case Pat.Var(name) =>
        field.foreach(slot => variableHandler.onVariable(name, field = slot))

      case wildcard: Pat.Wildcard =>
        field.foreach(slot => wildcardHandler.onWildcard(wildcard, field = slot))

      case Pat.Typed(inner, _) =>
        walk(pattern = inner, field = field, expected = expected)

      case Pat.Bind(_, inner) =>
        inner match {
          case _: Pat.Wildcard => ()
          case _               => walk(pattern = inner, field = field, expected = expected)
        }

      case Pat.Alternative(left, right) =>
        walk(pattern = left, field = field, expected = expected)
        walk(pattern = right, field = field, expected = expected)

      case Pat.Extract(fun, argClause) =>
        val fields = ExtractorFields.extractorFields(fun)
        argClause.values.zipWithIndex.foreach {
          case (Pat.Assign(label, inner), _) =>
            val nested = fields
              .flatMap(_.find(_.name == label.value).flatMap(_.tpe))
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = None, expected = nested)
          case (inner, index) =>
            val resolved = fields.flatMap(_.lift(index))
            val nested =
              resolved.flatMap(_.tpe).flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = resolved.map(_.name), expected = nested)
        }

      case Pat.Tuple(elements) =>
        elements.zipWithIndex.foreach {
          case (Pat.Assign(label, inner), _) =>
            val nested = expected
              .flatMap(info =>
                NamedTupleTypes.fieldType(info, label = label.value)
              )
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = None, expected = nested)
          case (inner, index) =>
            val nested = expected
              .flatMap(_.values.flatMap(_.lift(index)))
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = expected.flatMap(_.labels.lift(index)), expected = nested)
        }

      case Pat.ExtractInfix(left, _, argClause) =>
        walk(pattern = left, field = None, expected = None)
        argClause.values.foreach(inner => walk(pattern = inner, field = None, expected = None))

      case _ => ()
    }
}

private[namedtypes] object PatternWalker {

  trait VariableHandler {
    def onVariable(name: Term.Name, field: String): Unit
  }

  trait WildcardHandler {
    def onWildcard(wildcard: Pat.Wildcard, field: String): Unit
  }

  private val noVariableHandler = new VariableHandler {
    override def onVariable(
        @NonInjective name: Term.Name,
        @NonInjective field: String
    ): Unit = ()
  }

  private val noWildcardHandler = new WildcardHandler {
    override def onWildcard(
        @NonInjective wildcard: Pat.Wildcard,
        @NonInjective field: String
    ): Unit = ()
  }

  def walkVariables(
      tree: Tree
  )(handler: VariableHandler)(implicit doc: SemanticDocument): Unit =
    new PatternWalker(
      variableHandler = handler,
      wildcardHandler = noWildcardHandler
    ).walkTree(tree)

  def walkWildcards(
      tree: Tree
  )(handler: WildcardHandler)(implicit doc: SemanticDocument): Unit =
    new PatternWalker(
      variableHandler = noVariableHandler,
      wildcardHandler = handler
    ).walkTree(tree)
}
