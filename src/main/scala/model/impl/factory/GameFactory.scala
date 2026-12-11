package model.impl.factory

import model.*
import model.impl.*

import model.{Card, GamePhase, GameConfig}
import model.impl.{GameState, BettingState}

abstract private[model] class GameFactory:

  protected def createDeck(): Vector[Card]

  def newGame(): GameState =
    newGame(GameConfig.default)

  def newGame(config: GameConfig): GameState =
    val deck = createDeck()

    val playerCards    = deck.take(2)
    val dealerCards    = deck.slice(2, 4)
    val communityCards = deck.slice(4, 9)

    GameState(
      playerCards,
      dealerCards,
      communityCards,
      GamePhase.PreFlop,
      BettingState.initial(config)
    )
