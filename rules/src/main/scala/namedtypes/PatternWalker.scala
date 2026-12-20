package namedtypes

import scalafix.v1._

import scala.meta._

private[namedtypes] trait PatternHandler {
  def onVariable(name: Term.Name, field: String): Unit

  def onWildcard(wildcard: Pat.Wildcard, field: String): Unit
}

private[namedtypes] object PatternWalker {

  def walkTree(
      tree: Tree
  )(handler: PatternHandler)(implicit doc: SemanticDocument): Unit =
    tree match {
      case Term.Match(expression, cases) =>
        val expected = NamedTupleTypes.namedTupleOfTerm(expression)
        cases.foreach(caseClause =>
          walk(caseClause.pat, None, expected, handler)
        )

      case Term.PartialFunction(cases) =>
        cases.foreach(caseClause => walk(caseClause.pat, None, None, handler))

      case Term.Try(_, catchCases, _) =>
        catchCases.foreach(caseClause =>
          walk(caseClause.pat, None, None, handler)
        )

      case definition: Defn.Val =>
        val expected = NamedTupleTypes.namedTupleOfTerm(definition.rhs)
        definition.pats.foreach(pattern =>
          walk(pattern, None, expected, handler)
        )

      case definition: Defn.Var =>
        val expected = NamedTupleTypes.namedTupleOfTerm(definition.body)
        definition.pats.foreach(pattern =>
          walk(pattern, None, expected, handler)
        )

      case Enumerator.Generator(pattern, rhs) =>
        walk(pattern, None, NamedTupleTypes.namedTupleOfTerm(rhs), handler)

      case Enumerator.CaseGenerator(pattern, rhs) =>
        walk(pattern, None, NamedTupleTypes.namedTupleOfTerm(rhs), handler)

      case Enumerator.Val(pattern, rhs) =>
        walk(pattern, None, NamedTupleTypes.namedTupleOfTerm(rhs), handler)

      case _ => ()
    }

  private def walk(
      pattern: Pat,
      field: Option[String],
      expected: Option[NamedTupleTypes.NamedTupleInfo],
      handler: PatternHandler
  )(implicit doc: SemanticDocument): Unit =
    pattern match {
      case Pat.Var(name) =>
        field.foreach(slot => handler.onVariable(name, slot))

      case wildcard: Pat.Wildcard =>
        field.foreach(slot => handler.onWildcard(wildcard, slot))

      case Pat.Typed(inner, _) =>
        walk(inner, field, expected, handler)

      case Pat.Bind(_, inner) =>
        inner match {
          case _: Pat.Wildcard => ()
          case _               => walk(inner, field, expected, handler)
        }

      case Pat.Alternative(left, right) =>
        walk(left, field, expected, handler)
        walk(right, field, expected, handler)

      case Pat.Extract(fun, argClause) =>
        val fields = ExtractorFields.extractorFields(fun)
        argClause.values.zipWithIndex.foreach {
          case (Pat.Assign(label, inner), _) =>
            val nested = fields
              .flatMap(_.find(_.name == label.value).flatMap(_.tpe))
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(inner, None, nested, handler)
          case (inner, index) =>
            val resolved = fields.flatMap(_.lift(index))
            val nested =
              resolved.flatMap(_.tpe).flatMap(NamedTupleTypes.namedTupleInfo)
            walk(inner, resolved.map(_.name), nested, handler)
        }

      case Pat.Tuple(elements) =>
        elements.zipWithIndex.foreach {
          case (Pat.Assign(label, inner), _) =>
            val nested = expected
              .flatMap(NamedTupleTypes.fieldType(_, label.value))
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(inner, None, nested, handler)
          case (inner, index) =>
            val nested = expected
              .flatMap(_.values.flatMap(_.lift(index)))
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(inner, expected.flatMap(_.labels.lift(index)), nested, handler)
        }

      case Pat.ExtractInfix(left, _, argClause) =>
        walk(left, None, None, handler)
        argClause.values.foreach(inner => walk(inner, None, None, handler))

      case _ => ()
    }
}
