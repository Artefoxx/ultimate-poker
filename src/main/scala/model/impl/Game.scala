package model.impl

import model.*
import model.impl.*

import model.impl.factory.StandardGameFactory

private[model] object Game:

  def newGame(): GameState =
    val factory = new StandardGameFactory()
    factory.newGame()
