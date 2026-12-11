package model

import model.factory.StandardGameFactory

private[model] object Game:

  def newGame(): GameState =
    val factory = new StandardGameFactory()
    factory.newGame()
