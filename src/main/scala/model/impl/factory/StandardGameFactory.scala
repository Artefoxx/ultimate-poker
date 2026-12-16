package model.impl.factory

import data.*

import model.*
import model.impl.*

import model.impl.{Deck}

private[model] class StandardGameFactory extends GameFactory:

  override protected def createDeck(): Vector[Card] =
    Deck.shuffled
