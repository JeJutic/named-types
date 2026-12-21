package namedtypes

import enumeratum._

sealed trait MapMode extends EnumEntry with EnumEntry.Hyphencase

object MapMode extends Enum[MapMode] with ConfDecoderEnum[MapMode] {
  case object Deny extends MapMode
  case object SimpleNameOnly extends MapMode
  case object Allow extends MapMode

  val values = findValues

  override protected val configName: String = "NamedTypes.map"
}
