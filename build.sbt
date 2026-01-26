import org.typelevel.sbt.tpolecat.DevMode

ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.3.7"

ThisBuild / tpolecatDefaultOptionsMode := DevMode

lazy val tokenizer = project
  .enablePlugins(Html5LibTestsGenerator)
  .settings(
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect" % Versions.catsEffect,
      "org.typelevel" %% "kittens" % Versions.kittens,
      "org.gnieh" %% "fs2-data-json-circe" % Versions.fs2Data,
      "co.fs2" %% "fs2-io" % Versions.fs2,
      "org.typelevel" %% "log4cats-core" % Versions.log4cats,
      "org.typelevel" %% "log4cats-slf4j" % Versions.log4cats,
      "org.slf4j" % "slf4j-simple" % Versions.slf4j % Provided,
      "org.typelevel" %% "munit-cats-effect" % Versions.munitCatsEffect % Test
    ),
    testFrameworks += new TestFramework("munit.Framework"),
    scalafixDependencies ++= Seq(
      "org.typelevel" %% "typelevel-scalafix" % Versions.typelevelScalafix,
      "io.github.dedis" %% "scapegoat-scalafix" % Versions.scapegoatScalafix
    )
  )
