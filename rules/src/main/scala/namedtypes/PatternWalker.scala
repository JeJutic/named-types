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
        val expected = NamedTupleTypes.namedTupleOfTerm(term = expression)
        cases.foreach(caseClause =>
          walk(pattern = caseClause.pat, field = None, expected = expected, handler = handler)
        )

      case Term.PartialFunction(cases) =>
        cases.foreach(caseClause => walk(pattern = caseClause.pat, field = None, expected = None, handler = handler))

      case Term.Try(_, catchCases, _) =>
        catchCases.foreach(caseClause =>
          walk(pattern = caseClause.pat, field = None, expected = None, handler = handler)
        )

      case definition: Defn.Val =>
        val expected = NamedTupleTypes.namedTupleOfTerm(term = definition.rhs)
        definition.pats.foreach(pattern =>
          walk(pattern, field = None, expected = expected, handler = handler)
        )

      case definition: Defn.Var =>
        val expected = NamedTupleTypes.namedTupleOfTerm(term = definition.body)
        definition.pats.foreach(pattern =>
          walk(pattern, field = None, expected = expected, handler = handler)
        )

      case Enumerator.Generator(pattern, rhs) =>
        walk(pattern, field = None, expected = NamedTupleTypes.namedTupleOfTerm(term = rhs), handler = handler)

      case Enumerator.CaseGenerator(pattern, rhs) =>
        walk(pattern, field = None, expected = NamedTupleTypes.namedTupleOfTerm(term = rhs), handler = handler)

      case Enumerator.Val(pattern, rhs) =>
        walk(pattern, field = None, expected = NamedTupleTypes.namedTupleOfTerm(term = rhs), handler = handler)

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
        field.foreach(slot => handler.onVariable(name, field = slot))

      case wildcard: Pat.Wildcard =>
        field.foreach(slot => handler.onWildcard(wildcard, field = slot))

      case Pat.Typed(inner, _) =>
        walk(pattern = inner, field = field, expected = expected, handler = handler)

      case Pat.Bind(_, inner) =>
        inner match {
          case _: Pat.Wildcard => ()
          case _               => walk(pattern = inner, field = field, expected = expected, handler = handler)
        }

      case Pat.Alternative(left, right) =>
        walk(pattern = left, field = field, expected = expected, handler = handler)
        walk(pattern = right, field = field, expected = expected, handler = handler)

      case Pat.Extract(fun, argClause) =>
        val fields = ExtractorFields.extractorFields(fun)
        argClause.values.zipWithIndex.foreach {
          case (Pat.Assign(label, inner), _) =>
            val nested = fields
              .flatMap(_.find(_.name == label.value).flatMap(_.tpe))
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = None, expected = nested, handler = handler)
          case (inner, index) =>
            val resolved = fields.flatMap(_.lift(index))
            val nested =
              resolved.flatMap(_.tpe).flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = resolved.map(_.name), expected = nested, handler = handler)
        }

      case Pat.Tuple(elements) =>
        elements.zipWithIndex.foreach {
          case (Pat.Assign(label, inner), _) =>
            val nested = expected
              .flatMap(info =>
                NamedTupleTypes.fieldType(info, label = label.value)
              )
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = None, expected = nested, handler = handler)
          case (inner, index) =>
            val nested = expected
              .flatMap(_.values.flatMap(_.lift(index)))
              .flatMap(NamedTupleTypes.namedTupleInfo)
            walk(pattern = inner, field = expected.flatMap(_.labels.lift(index)), expected = nested, handler = handler)
        }

      case Pat.ExtractInfix(left, _, argClause) =>
        walk(pattern = left, field = None, expected = None, handler = handler)
        argClause.values.foreach(inner => walk(pattern = inner, field = None, expected = None, handler = handler))

      case _ => ()
    }
}
