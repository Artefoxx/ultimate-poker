package model.impl.state

import model.data.*

import model.impl.*

import model.*
import model.impl.command.GameCommand

private[model] trait PhaseState:
  def afterAction(
      game: GameState,
      command: GameCommand
  ): GameState

private[model] object PhaseState:
  def from(phase: GamePhase): PhaseState =
    phase match
      case GamePhase.PreFlop  => PreFlopState
      case GamePhase.Flop     => FlopState
      case GamePhase.River    => RiverState
      case GamePhase.Showdown => ShowdownState
