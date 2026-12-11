package model.command
import model.GameState

private[model] trait GameCommand:
  def execute(game: GameState): GameState

  def undo(previousGame: GameState): GameState =
    previousGame
