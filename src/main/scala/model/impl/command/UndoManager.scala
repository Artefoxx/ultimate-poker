package model.impl.command

import model.*
import model.impl.*

import model.impl.GameState

private[model] case class UndoManager(
    history: List[(GameCommand, GameState)] = Nil,
    redoHistory: List[(GameCommand, GameState)] = Nil
):

  def record(
      command: GameCommand,
      previousGame: GameState
  ): UndoManager =
    copy(
      history = (command, previousGame) :: history,
      redoHistory = Nil
    )

  def undo(currentGame: GameState): Option[(GameState, UndoManager)] =
    history match
      case Nil =>
        None

      case (command, previousGame) :: remaining =>
        val restoredGame = command.undo(previousGame)

        val updatedManager = copy(
          history = remaining,
          redoHistory = (command, currentGame) :: redoHistory
        )

        Some((restoredGame, updatedManager))

  def redo(currentGame: GameState): Option[(GameState, UndoManager)] =
    redoHistory match
      case Nil =>
        None

      case (command, nextGame) :: remaining =>
        val updatedManager = copy(
          history = (command, currentGame) :: history,
          redoHistory = remaining
        )

        Some((nextGame, updatedManager))
