package model.impl.command

import model.*
import model.impl.*
import model.impl.GameState

private[model] trait GameCommand:
  def execute(game: GameState): GameState

  def undo(previousGame: GameState): GameState =
    previousGame
