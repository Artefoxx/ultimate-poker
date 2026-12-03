package controller
import observer.{Observer, Observable}
import command.{GameCommand, UndoManager}
import validation.BetValidationChain
import state.PhaseState
import factory.{GameFactory, StandardGameFactory}
import model.*
import scala.util.{Try, Success, Failure}
import command.{GameCommand, UndoManager, NextRoundCommand}

class GameController(gameFactory: GameFactory = new StandardGameFactory()) extends Observable:

  private var game: GameState = gameFactory.newGame()
  private var undoManager: UndoManager = UndoManager()

  def getGameState: GameState = game

  private var observers: Vector[Observer] = Vector.empty

  override def add(observer: Observer): Unit =
    observers = observers :+ observer

  override def remove(observer: Observer): Unit =
    observers = observers.filterNot(o => o == observer)

  override def notifyObservers(): Unit =
    observers.foreach(o => o.update())

  
  def executeCommand(command: GameCommand): Either[String, Unit] =
    BetValidationChain.validator.validate(game, command) match
      case Left(error) =>
        Left(error)

      case Right(_) =>
        val previousGame = game

        val result = Try {
          val currentState = PhaseState.from(game.phase)
          val updatedGame = command.execute(game)

          val nextGame = currentState.afterAction(updatedGame, command)

          if nextGame.phase == GamePhase.Showdown then 
            RoundSettlement.settle(nextGame)
          else 
            nextGame

        }

        result match
          case Success(newGame) =>
            game = newGame
            undoManager = undoManager.record(command, previousGame)

            notifyObservers()
            Right(())

          case Failure(exception) =>
            Left(exception.getMessage)

  def undo(): Either[String, Unit] = 
    undoManager.undo(game) match
      case None => 
        Left("Nothing to undo")
      
      case Some((restoredGame, updatedManager)) =>
        game = restoredGame 
        undoManager = updatedManager

        notifyObservers()
        Right(())
  def redo(): Either[String, Unit] =
  undoManager.redo(game) match
    case None =>
      Left("Nothing to redo")

    case Some((restoredGame, updatedManager)) =>
      game = restoredGame
      undoManager = updatedManager

      notifyObservers()
      Right(())
  
  def nextRound(): Either[String, Unit] =

    val command = NextRoundCommand(gameFactory)
    val previousGame = game

    Try(command.execute(game)) match
      
      case Success(newGame) =>
        game = newGame

        undoManager = undoManager.record(command, previousGame)

        notifyObservers()
        Right(())

      case Failure(exception) => 
        Left(exception.getMessage)
    
    
