package model.factory

import model.{Card, Deck}

private[model] class StandardGameFactory extends GameFactory:

    override protected def createDeck(): Vector[Card] =
        Deck.shuffled
