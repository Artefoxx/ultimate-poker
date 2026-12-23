package controller.impl

import data.*

import controller.ControllerInterface

import observer.{Observer, Observable}
import model.ModelInterface
import scala.util.Try

private[controller] class GameController(model: ModelInterface)
    extends Observable
    with ControllerInterface:

  private var observers: Vector[Observer] =
    Vector.empty

  override def getGameSnapshot: GameSnapshot =
    model.getGameSnapshot

  override def add(observer: Observer): Unit =
    observers = observers :+ observer

  override def remove(observer: Observer): Unit =
    observers = observers.filterNot(o => o == observer)

  override def notifyObservers(): Unit =
    observers.foreach(observer => observer.update())

  private def handleResult(
      result: Either[String, Unit]
  ): Either[String, Unit] =

    result match
      case Right(_) =>
        notifyObservers()
        Right(())

      case Left(error) =>
        Left(error)

  override def check(): Either[String, Unit] =
    handleResult(model.execute(GameAction.Check))

  override def play(multiplier: Int): Either[String, Unit] =
    handleResult(model.execute(GameAction.Play(multiplier)))

  override def fold(): Either[String, Unit] =
    handleResult(model.execute(GameAction.Fold))

  override def canCheck: Boolean =
    model.canExecute(GameAction.Check)

  override def canPlay(multiplier: Int): Boolean =
    model.canExecute(GameAction.Play(multiplier))

  override def canFold: Boolean =
    model.canExecute(GameAction.Fold)

  override def undo(): Either[String, Unit] =
    handleResult(model.undo())

  override def redo(): Either[String, Unit] =
    handleResult(model.redo())

  override def nextRound(): Either[String, Unit] =
    handleResult(model.nextRound())

  override def save(): Either[String, Unit] =
    model.save()

  override def load(): Either[String, Unit] =
    handleResult(model.load())

  override def executeInput(input: String): Either[String, Unit] =

    val normalizedInput = input.trim.toLowerCase

    normalizedInput match

      case "check" =>
        check()

      case "fold" =>
        fold()

      case value if value.startsWith("play ") =>

        val multiplier = value.stripPrefix("play ").trim

        Try(multiplier.toInt).toOption match

          case Some(number) =>
            play(number)

          case None =>
            Left("Unknown command")

      case "save" =>
        save()

      case "load" =>
        load()

      case _ =>
        Left("Unknown command")
