ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.7.4"

lazy val tokenizer = project
  .enablePlugins(Html5LibTests)
  .settings(
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect" % "3.6.3",
      "org.typelevel" %% "munit-cats-effect" % "2.1.0" % Test
    ),
    testFrameworks += new TestFramework("munit.Framework")
  )
