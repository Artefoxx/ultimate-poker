package model.impl.state

import model.data.*

import model.impl.*

import model.*
import model.impl.command.*

private[model] case object PreFlopState extends PhaseState:
  override def afterAction(
      game: GameState,
      command: GameCommand
  ): GameState =
    command match
      case CheckCommand =>
        game.copy(phase = GamePhase.Flop)

      case PlayCommand(_) =>
        game.copy(phase = GamePhase.Showdown)

      case _ =>
        throw new IllegalArgumentException(
          "Invalid action during PreFlop"
        )

private[model] case object FlopState extends PhaseState:
  override def afterAction(
      game: GameState,
      command: GameCommand
  ): GameState =
    command match
      case CheckCommand =>
        game.copy(phase = GamePhase.River)

      case PlayCommand(_) =>
        game.copy(phase = GamePhase.Showdown)

      case _ =>
        throw new IllegalArgumentException(
          "Invalid action during Flop"
        )

private[model] case object RiverState extends PhaseState:

  override def afterAction(
      game: GameState,
      command: GameCommand
  ): GameState =
    command match
      case PlayCommand(_) | FoldCommand =>
        game.copy(phase = GamePhase.Showdown)

      case _ =>
        throw new IllegalArgumentException(
          "Invalid action during River"
        )

private[model] case object ShowdownState extends PhaseState:

  override def afterAction(
      game: GameState,
      command: GameCommand
  ): GameState =
    throw new IllegalArgumentException(
      "The game is already finished"
    )
