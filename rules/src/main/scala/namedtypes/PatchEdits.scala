package namedtypes

import scalafix.v1._

import scala.collection.mutable
import scala.meta._

private[namedtypes] object PatchEdits {

  final case class Edit(offset: Int, patch: Patch)

  def editAt(tree: Tree, text: String): Edit =
    Edit(offset = tree.pos.start, patch = Patch.addLeft(tree, text))

  def deduplicate(edits: List[Edit]): List[Edit] = {
    val seen = mutable.HashSet.empty[Int]
    edits.filter(edit => seen.add(edit.offset))
  }
}
