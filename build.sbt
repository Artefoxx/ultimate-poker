ThisBuild / scalaVersion := "3.9.0"

name := "ultimate-poker"

version := "0.1.0"

libraryDependencies +=
  "org.scalatest" %% "scalatest" % "3.2.19" % Test

libraryDependencies +=
  "org.scala-lang.modules" %% "scala-swing" % "3.0.0"

Compile / run / fork         := true
Compile / run / connectInput := true
Compile / run / mainClass    := Some("runPokerWithGui")

libraryDependencies +=
  "org.scalamock" %% "scalamock-scalatest" % "7.6.3" % Test

libraryDependencies +=
  "com.google.inject" % "guice" % "7.0.0"

libraryDependencies +=
  "com.tngtech.archunit" % "archunit" % "1.4.1" % Test

// SE12 - File IO
libraryDependencies +=
  "org.scala-lang.modules" %% "scala-xml" % "2.4.0"

libraryDependencies +=
  "org.playframework" %% "play-json" % "3.0.6"
