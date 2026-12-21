package namedtypes

import enumeratum._

sealed trait MacroCallsMode extends EnumEntry with EnumEntry.Lowercase

object MacroCallsMode extends Enum[MacroCallsMode] with ConfDecoderEnum[MacroCallsMode] {
  case object All extends MacroCallsMode
  case object None extends MacroCallsMode

  val values = findValues

  override protected val configName: String =
    "NamedTypes.ignored.macroCalls"
}
