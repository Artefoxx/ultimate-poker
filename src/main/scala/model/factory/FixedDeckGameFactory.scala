package model.factory

import model.Card

private[model] class FixedDeckGameFactory(deck: Vector[Card]) extends GameFactory:
    override protected def createDeck(): Vector[Card] =
        deck
