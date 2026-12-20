package namedtypes

import scalafix.v1._

import scala.collection.mutable
import scala.meta._

private[namedtypes] object PatchEdits {

  final case class Edit(offset: Int, patch: Patch)

  def editAt(tree: Tree, text: String): Edit =
    Edit(offset = tree.pos.start, patch = Patch.addLeft(tree, text))

  def deduplicate(edits: List[Edit]): List[Patch] = {
    val seen = mutable.HashSet.empty[Int]
    edits.flatMap { edit =>
      if (seen.add(edit.offset)) Some(edit.patch) else None
    }
  }
}
