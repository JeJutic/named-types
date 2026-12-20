import sbt._

object BootstrapCommand {

  private val ruleProjects = Seq("rules2_12", "rules2_13")

  private val lintProjects =
    Seq(
      "rules2_12",
      "rules2_13",
      "testsTarget2_12",
      "testsTarget2_13",
      "testsTarget3"
    )

  val bootstrap: Command =
    command("bootstrap", check = false)

  val bootstrapCheck: Command =
    command("bootstrapCheck", check = true)

  private def command(name: String, check: Boolean): Command = {
    val action = if (check) "check" else "apply"
    Command.command(
      name,
      Help.briefDetail(
        Seq(
          name -> s"Publish the rules locally, then $action them on the project's own sources"
        )
      )
    ) { state =>
      val originalProject = Project.extract(state).currentRef.project
      val scalafixCommand =
        if (check) "scalafixAll --check" else "scalafixAll"

      val disablePublish = ruleProjects.map(disableScalafixOnCompile)
      val publish = ruleProjects.map(id => s"$id / publishLocal")
      val disableLint = lintProjects.map(disableScalafixOnCompile)
      val lint =
        Seq(
          "project rules2_13",
          scalafixCommand,
          "project testsTarget2_13",
          scalafixCommand
        )

      val commands =
        disablePublish ++ publish ++ Seq("reload") ++ disableLint ++ lint ++
          Seq("reload", s"project $originalProject")

      state.copy(
        remainingCommands =
          commands.toList.map(Exec(_, None)) ++ state.remainingCommands
      )
    }
  }

  private def disableScalafixOnCompile(project: String): String =
    s"""set LocalProject("$project") / scalafixOnCompile := false"""
}
