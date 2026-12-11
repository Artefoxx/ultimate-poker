package model

import model.data.*

import model.*
import model.impl.*

import model.impl.factory.{GameFactory, FixedDeckGameFactory}

object TestModelFactory:

  def fixedDeck(deck: Vector[Card]): ModelInterface =
    new GameModel(new FixedDeckGameFactory(deck))

  def defaultDeck: Vector[Card] =
    Deck.full

  private def cards(game: GameState): Vector[Card] =
    game.playerCards ++ game.dealerCards ++ game.communityCards

  def winningDeck: Vector[Card] =
    cards(RoundTestData.winningGame)

  def losingDeck: Vector[Card] =
    cards(RoundTestData.losingGame)

  def tieDeck: Vector[Card] =
    cards(RoundTestData.tieGame)

  def snapshot(
      phase: GamePhase = GamePhase.PreFlop,
      deck: Vector[Card] = defaultDeck
  ): GameSnapshot =
    val game = new FixedDeckGameFactory(deck).newGame()
    GameSnapshotBuilder.from(game.copy(phase = phase))

  def winningSnapshot: GameSnapshot =
    GameSnapshotBuilder.from(
      RoundTestData.winningGame.copy(
        phase = GamePhase.Showdown
      )
    )

  def showdownWithBalance(balance: Int): ModelInterface =
    val factory = new GameFactory:

      override protected def createDeck(): Vector[Card] =
        winningDeck

      override def newGame(config: GameConfig): GameState =
        val game = RoundTestData.winningGame

        game.copy(
          phase = GamePhase.Showdown,
          betting = game.betting.copy(
            playerBalance = balance
          )
        )

    new GameModel(factory)
