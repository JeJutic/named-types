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

  private def command(name: String, check: Boolean): Command =
    Command.command(
      name,
      Help.briefDetail(
        Seq(
          name -> s"Publish the rules locally, then ${if (check) "check" else "apply"} them on the project's own sources"
        )
      )
    ) { state =>
      val scalafixCommand =
        if (check) "scalafixAll --check" else "scalafixAll"

      state.copy(
        remainingCommands =
          (ruleProjects.map(disableScalafixOnCompile) ++
            ruleProjects.map(id => s"$id / publishLocal") ++
            Seq("reload") ++
            lintProjects.map(disableScalafixOnCompile) ++
            Seq(
              "project rules2_13",
              scalafixCommand,
              "project testsTarget2_13",
              scalafixCommand
            ) ++
            Seq(
              "reload",
              s"project ${Project.extract(state).currentRef.project}"
            )).toList.map(Exec(_, None)) ++ state.remainingCommands
      )
    }

  private def disableScalafixOnCompile(project: String): String =
    s"""set LocalProject("$project") / scalafixOnCompile := false"""
}
