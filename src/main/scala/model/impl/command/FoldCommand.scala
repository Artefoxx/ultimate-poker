package model.impl.command

import model.*
import model.impl.*

import model.impl.GameState

private[model] case object FoldCommand extends GameCommand:

  override def execute(game: GameState): GameState =
    val updatedBetting = game.betting.copy(
      folded = true
    )

    game.copy(betting = updatedBetting)
