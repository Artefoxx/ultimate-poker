package model.impl.command

import model.impl.*

import model.*

private[model] case object CheckCommand extends GameCommand:

  override def execute(game: GameState): GameState =
    game
