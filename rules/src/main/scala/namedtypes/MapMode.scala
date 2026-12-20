package namedtypes

import enumeratum._
import metaconfig.{Conf, ConfDecoder, Configured}

sealed trait MapMode extends EnumEntry with EnumEntry.Hyphencase

object MapMode extends Enum[MapMode] {
  case object Deny extends MapMode
  case object SimpleNameOnly extends MapMode
  case object Allow extends MapMode

  val values = findValues

  implicit val decoder: ConfDecoder[MapMode] =
    ConfDecoder.from { conf =>
      conf match {
        case Conf.Str(value) =>
          withNameInsensitiveOption(name = value) match {
            case Some(mode) => Configured.ok(e = mode)
            case None =>
              Configured.error(
                message = s"NamedTypes.map must be one of " +
                  s"${values.map(_.entryName).mkString(", ")}, got '$value'"
              )
          }
        case other =>
          Configured.error(
            message = s"NamedTypes.map must be a string, got ${other.toString}"
          )
      }
    }
}
