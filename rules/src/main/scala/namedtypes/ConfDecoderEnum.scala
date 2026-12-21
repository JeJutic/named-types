package namedtypes

import enumeratum._
import metaconfig.{Conf, ConfDecoder, Configured}

trait ConfDecoderEnum[A <: EnumEntry] { self: Enum[A] =>
  protected def configName: String

  implicit val decoder: ConfDecoder[A] =
    ConfDecoder.from { conf =>
      conf match {
        case Conf.Str(value) =>
          self.withNameInsensitiveOption(name = value) match {
            case Some(mode) => Configured.ok(e = mode)
            case None =>
              Configured.error(
                message = s"$configName must be one of " +
                  s"${self.values.map(_.entryName).mkString(", ")}, got '$value'"
              )
          }
        case other =>
          Configured.error(
            message = s"$configName must be a string, got ${other.toString}"
          )
      }
    }
}
