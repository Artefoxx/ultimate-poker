package model.impl

import model.data.*

import model.impl.*

import model.*

import model.impl.command.{
  GameCommand,
  CheckCommand,
  PlayCommand,
  FoldCommand,
  NextRoundCommand,
  UndoManager
}

import model.impl.factory.{GameFactory, StandardGameFactory}
import model.impl.validation.BetValidationChain
import model.impl.state.PhaseState
import scala.util.{Try, Success, Failure}

private[model] class GameModel(
    gameFactory: GameFactory = new StandardGameFactory(),
    config: GameConfig = GameConfig.default
) extends ModelInterface:

  private var game: GameState =
    gameFactory.newGame(config)

  private var undoManager: UndoManager =
    UndoManager()

  override def getGameSnapshot: GameSnapshot =
    GameSnapshotBuilder.from(game)

  private def toCommand(action: GameAction): GameCommand =
    action match
      case GameAction.Check =>
        CheckCommand

      case GameAction.Fold =>
        FoldCommand

      case GameAction.Play(multiplier) =>
        PlayCommand(multiplier)

  override def canExecute(action: GameAction): Boolean =
    BetValidationChain.validator
      .validate(game, toCommand(action))
      .isRight

  override def execute(action: GameAction): Either[String, Unit] =
    executeCommand(toCommand(action))

  private def executeCommand(
      command: GameCommand
  ): Either[String, Unit] =

    BetValidationChain.validator.validate(game, command) match

      case Left(error) =>
        Left(error)

      case Right(_) =>

        val previousGame = game

        val result = Try {

          val currentState = PhaseState.from(game.phase)

          val updatedGame = command.execute(game)

          val nextGame =
            currentState.afterAction(updatedGame, command)

          if nextGame.phase == GamePhase.Showdown then
            RoundSettlement.settle(nextGame)
          else nextGame
        }

        result match

          case Success(newGame) =>

            game = newGame

            undoManager = undoManager.record(command, previousGame)

            Right(())

          case Failure(exception) =>
            Left(exception.getMessage)

  override def undo(): Either[String, Unit] =

    undoManager.undo(game) match

      case None =>
        Left("Nothing to undo")

      case Some((restoredGame, updatedManager)) =>

        game = restoredGame
        undoManager = updatedManager

        Right(())

  override def redo(): Either[String, Unit] =

    undoManager.redo(game) match

      case None =>
        Left("Nothing to redo")

      case Some((restoredGame, updatedManager)) =>

        game = restoredGame
        undoManager = updatedManager

        Right(())

  override def nextRound(): Either[String, Unit] =

    val command      = NextRoundCommand(gameFactory)
    val previousGame = game

    Try(command.execute(game)) match

      case Success(newGame) =>

        game = newGame

        undoManager = undoManager.record(command, previousGame)

        Right(())

      case Failure(exception) =>
        Left(exception.getMessage)
