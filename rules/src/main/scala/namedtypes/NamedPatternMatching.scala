package namedtypes

import fullname.FullName
import metaconfig.Configured
import scalafix.v1._

import scala.collection.mutable
import scala.meta._

@FullName
final case class NamedPatternMatchingConfig(
    mode: String = "prefix",
    ignored: List[String] = List("value")
)

@FullName
object NamedPatternMatchingConfig {
  val default: NamedPatternMatchingConfig = NamedPatternMatchingConfig()

  implicit val surface: metaconfig.generic.Surface[NamedPatternMatchingConfig] =
    metaconfig.generic.deriveSurface[NamedPatternMatchingConfig]

  implicit val decoder: metaconfig.ConfDecoder[NamedPatternMatchingConfig] =
    metaconfig.generic.deriveDecoder(default)
}

final class NamedPatternMatching(config: NamedPatternMatchingConfig)
    extends SemanticRule("NamedPatternMatching") {

  def this() = this(NamedPatternMatchingConfig.default)

  override def withConfiguration(
      configuration: Configuration
  ): Configured[Rule] =
    configuration.conf
      .getOrElse("NamedPatternMatching")(this.config)
      .andThen { newConfig =>
        val mode = newConfig.mode.toLowerCase
        if (NamedPatternMatching.modes.contains(mode))
          Configured.ok(new NamedPatternMatching(newConfig.copy(mode = mode)))
        else
          Configured.error(
            s"NamedPatternMatching.mode must be one of " +
              s"${NamedPatternMatching.modes.mkString(", ")}, got '${newConfig.mode}'"
          )
      }

  override def fix(implicit doc: SemanticDocument): Patch = {
    val diagnostics = mutable.ListBuffer.empty[Diagnostic]

    val handler = new PatternHandler {
      override def onVariable(
          name: Term.Name,
          field: String
      ): Unit =
        if (
          !config.ignored.contains(field) &&
          !NamedPatternMatching.matches(config.mode, name.value, field)
        ) {
          diagnostics += PatternVariableDiagnostic(
            name,
            NamedPatternMatching.message(config.mode, name.value, field)
          )
        }

      override def onWildcard(
          wildcard: Pat.Wildcard,
          field: String
      ): Unit = ()
    }

    doc.tree.collect { case tree =>
      PatternWalker.walkTree(tree)(handler)
      ()
    }

    diagnostics.toList.map(Patch.lint).asPatch
  }
}

object NamedPatternMatching {

  private[namedtypes] val modes: Set[String] =
    Set("prefix", "exact", "suffix")

  private[namedtypes] def matches(
      mode: String,
      variable: String,
      field: String
  ): Boolean =
    mode match {
      case "exact"  => variable == field
      case "suffix" => matchesSuffix(variable, field)
      case _        => matchesPrefix(variable, field)
    }

  private[namedtypes] def message(
      mode: String,
      variable: String,
      field: String
  ): String =
    mode match {
      case "exact" =>
        s"Pattern variable '$variable' must be named '$field'."
      case "suffix" =>
        s"Pattern variable '$variable' must end with '$field' or " +
          s"'${capitalize(field)}'."
      case _ =>
        s"Pattern variable '$variable' must start with '$field' followed by " +
          "an uppercase letter, digit, or underscore."
    }

  private def matchesPrefix(variable: String, field: String): Boolean =
    variable == field ||
      (variable.startsWith(field) && {
        val next = variable.charAt(field.length)
        next.isUpper || next.isDigit || next == '_'
      })

  private def matchesSuffix(variable: String, field: String): Boolean =
    variable.endsWith(field) || variable.endsWith(capitalize(field))

  private def capitalize(value: String): String =
    if (value.isEmpty) value
    else value.charAt(0).toUpper + value.substring(1)
}

private[namedtypes] final case class PatternVariableDiagnostic(
    name: Term.Name,
    message: String
) extends Diagnostic {
  override def position: Position = name.pos
}
