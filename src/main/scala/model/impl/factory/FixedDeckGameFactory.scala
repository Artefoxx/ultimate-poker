package model.impl.factory

import model.data.*

import model.*
import model.impl.*

private[model] class FixedDeckGameFactory(deck: Vector[Card])
    extends GameFactory:
  override protected def createDeck(): Vector[Card] =
    deck
