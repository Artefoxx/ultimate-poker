package model.impl.factory

import model.*
import model.impl.*

import model.{Card}
import model.impl.{Deck}

private[model] class StandardGameFactory extends GameFactory:

  override protected def createDeck(): Vector[Card] =
    Deck.shuffled
