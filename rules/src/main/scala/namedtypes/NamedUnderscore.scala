package namedtypes

import scalafix.v1._

import scala.collection.mutable
import scala.meta._

final class NamedUnderscore extends SemanticRule("NamedUnderscore") {

  override def fix(implicit doc: SemanticDocument): Patch = {
    val edits = mutable.ListBuffer.empty[PatchEdits.Edit]

    val handler = new PatternHandler {
      override def onVariable(name: Term.Name, field: String): Unit = ()

      override def onWildcard(
          wildcard: Pat.Wildcard,
          field: String
      ): Unit = {
        val safeField = field.replace("*/", "* /")
        if (!isDocumented(wildcard, field = safeField)) {
          edits += PatchEdits.editAt(tree = wildcard, text = s"/*$safeField*/ ")
        }
      }
    }

    doc.tree.collect { case tree =>
      PatternWalker.walkTree(tree)(handler)
      ()
    }

    PatchEdits.deduplicate(edits = edits.toList).map(_.patch).asPatch
  }

  private def documentedField(
      wildcard: Pat.Wildcard
  ): Option[String] = {
    val text = wildcard.pos.input.text
    var end = wildcard.pos.start - 1
    while (end >= 0 && text.charAt(end).isWhitespace) end -= 1
    if (end < 1 || text.charAt(end) != '/' || text.charAt(end - 1) != '*')
      None
    else {
      var start = end - 1
      while (
        start >= 1 &&
        !(text.charAt(start - 1) == '/' && text.charAt(start) == '*')
      ) start -= 1
      if (start >= 1) Some(text.substring(start + 1, end - 1).trim)
      else None
    }
  }

  private def isDocumented(
      wildcard: Pat.Wildcard,
      field: String
  ): Boolean =
    documentedField(wildcard).contains(field)
}
