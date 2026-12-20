import sbt.internal.util.Attributed
import xsbti.HashedVirtualFileRef

lazy val V = _root_.scalafix.sbt.BuildInfo

lazy val rulesCrossVersions = Seq(V.scala213, V.scala212)
lazy val scala3Version = "3.10.0"
lazy val namedTypesVersion = "0.1.0-SNAPSHOT"
lazy val fullnameVersion = "0.1.0-SNAPSHOT"
lazy val injectiveVersion = "0.1.0-SNAPSHOT"
lazy val enumeratumVersion = "1.9.9"
lazy val scalatestVersion = "3.2.20"
lazy val taggedTestDependencies = Seq(
  "org.scalatest" %% "scalatest" % scalatestVersion,
  "pl.iterators" %% "kebs-tagged" % "2.3.0",
  "org.typelevel" %% "cats-core" % "2.13.0",
  "dev.optics" %% "monocle-core" % "3.3.0"
)
lazy val kindProjectorPlugin = compilerPlugin(
  ("org.typelevel" % "kind-projector" % "0.13.4")
    .cross(CrossVersion.full)
)
lazy val fixtureSupportDirectory =
  file("support/src/main/scala-2.13").getAbsoluteFile

organization := "jejutic"
version := namedTypesVersion

def selfScalafixDependencies(scalaVersion: String): Seq[ModuleID] = {
  val binaryVersion = CrossVersion.binaryScalaVersion(scalaVersion)
  val rulesBinaryVersion = binaryVersion match {
    case "2.12" | "2.13" => binaryVersion
    case _               => "2.13"
  }
  Seq(
    "jejutic" % s"named-types-scalafix_$rulesBinaryVersion" % namedTypesVersion,
    "jejutic" % s"fullname-scalafix_$rulesBinaryVersion" % fullnameVersion,
    "jejutic" % s"injective-scalafix_$rulesBinaryVersion" % injectiveVersion
  )
}

commands ++= Seq(
  BootstrapCommand.bootstrap,
  BootstrapCommand.bootstrapCheck
)

licenses := List(
  "Apache-2.0" -> uri("https://www.apache.org/licenses/LICENSE-2.0")
)

lazy val root = (project in file("."))
  .aggregate(
    (rules.projectRefs ++
      input.projectRefs ++
      output.projectRefs ++
      tests.projectRefs)*
  )
  .settings(
    name := "named-types",
    publish / skip := true
  )

lazy val rules = projectMatrix
  .settings(
    moduleName := "named-types-scalafix",
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    scalafixOnCompile := true,
    scalafixConfig := Some((ThisBuild / baseDirectory).value / ".scalafix.conf"),
    scalafixDependencies ++= selfScalafixDependencies(scalaVersion.value),
    libraryDependencies ++= Seq(
      "ch.epfl.scala" %% "scalafix-core" % V.scalafixVersion,
      "com.beachape" %% "enumeratum" % enumeratumVersion,
      "jejutic" %% "injective-annotations" % injectiveVersion % Provided
    )
  )
  .defaultAxes(VirtualAxis.jvm)
  .jvmPlatform(rulesCrossVersions)

lazy val input = projectMatrix
  .settings(
    publish / skip := true,
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    Test / semanticdbEnabled := true,
    Test / semanticdbVersion := scalafixSemanticdb.revision,
    scalafixOnCompile := false,
    Compile / scalafix / skip := true,
    Test / scalafix / skip := true
  )
  .defaultAxes(VirtualAxis.jvm)
  .jvmPlatform(scalaVersions = Seq(V.scala212, scala3Version))
  .jvmPlatform(
    scalaVersions = Seq(V.scala213),
    settings = Seq(
      libraryDependencies ++= taggedTestDependencies :+ kindProjectorPlugin,
      Compile / unmanagedSourceDirectories += fixtureSupportDirectory
    )
  )

lazy val output = projectMatrix
  .settings(
    publish / skip := true,
    scalafixOnCompile := false,
    Compile / scalafix / skip := true,
    Test / scalafix / skip := true
  )
  .defaultAxes(VirtualAxis.jvm)
  .jvmPlatform(scalaVersions = Seq(V.scala212, scala3Version))
  .jvmPlatform(
    scalaVersions = Seq(V.scala213),
    settings = Seq(
      libraryDependencies ++= taggedTestDependencies :+ kindProjectorPlugin,
      Compile / unmanagedSourceDirectories += fixtureSupportDirectory
    )
  )

lazy val tests = projectMatrix
  .settings(
    publish / skip := true,
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    scalafixOnCompile := true,
    scalafixConfig := Some(
      (ThisBuild / baseDirectory).value / "tests" / ".scalafix.conf"
    ),
    scalafixDependencies ++= selfScalafixDependencies(scalaVersion.value),
    libraryDependencies +=
      ("jejutic" %% "injective-scalafix" % injectiveVersion)
        .cross(CrossVersion.for3Use2_13),
    scalafixTestkitOutputSourceDirectories :=
      TargetAxis.resolve(output, Compile / unmanagedSourceDirectories).value,
    scalafixTestkitInputSourceDirectories := {
      val compileDirs =
        TargetAxis.resolve(input, Compile / unmanagedSourceDirectories).value
      val testDirs =
        TargetAxis.resolve(input, Test / unmanagedSourceDirectories).value
      (compileDirs ++ testDirs).filterNot(_ == fixtureSupportDirectory)
    },
    scalafixTestkitInputClasspath := {
      val classpath =
        TargetAxis.resolve(input, Test / fullClasspath).value
      val semanticdbRoots = Seq(
        TargetAxis.resolve(input, Compile / semanticdbTargetRoot).value,
        TargetAxis.resolve(input, Test / semanticdbTargetRoot).value
      )
      classpath ++ semanticdbRoots.map(root =>
        Attributed.blank[HashedVirtualFileRef](
          fileConverter.value.toVirtualFile(root.toPath)
        )
      )
    },
    scalafixTestkitInputScalacOptions :=
      TargetAxis.resolve(input, Compile / scalacOptions).value,
    scalafixTestkitInputScalaVersion :=
      TargetAxis.resolve(input, Compile / scalaVersion).value
  )
  .defaultAxes(
    ((rulesCrossVersions :+ scala3Version)
      .map(VirtualAxis.scalaABIVersion) :+ VirtualAxis.jvm)*
  )
  .jvmPlatform(
    scalaVersions = Seq(V.scala212),
    axisValues = Seq(TargetAxis(V.scala212)),
    settings = Seq()
  )
  .jvmPlatform(
    scalaVersions = Seq(V.scala213),
    axisValues = Seq(TargetAxis(V.scala213)),
    settings = Seq()
  )
  .jvmPlatform(
    scalaVersions = Seq(scala3Version),
    axisValues = Seq(TargetAxis(scala3Version)),
    settings = Seq(ThisProject / allowMismatchScala := true)
  )
  .dependsOn(rules)
  .enablePlugins(ScalafixTestkitPlugin)
