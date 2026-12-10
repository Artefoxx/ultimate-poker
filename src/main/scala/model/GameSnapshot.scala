package model

import model.strategy.{
  HandAnalysis,
  FiveCardStrategy,
  SevenCardStrategy
}

case class GameSnapshot(
    phase: GamePhase,
    playerBalance: Int,
    ante: Int,
    blind: Int,
    playBet: Int,
    folded: Boolean,
    playerCards: Vector[Card],
    communityCards: Vector[Card],
    dealerCards: Vector[Card],
    playerHand: Option[HandRank],
    dealerHand: Option[HandRank],
    outcome: Option[RoundOutcome],
    canStartNextRound: Boolean
)

object GameSnapshot:

  private val handAnalysis = new HandAnalysis(
    FiveCardStrategy,
    SevenCardStrategy
  )

  private[model] def from(game: GameState): GameSnapshot =

    val visibleCards = game.phase match
      case GamePhase.PreFlop  => 0
      case GamePhase.Flop     => 3
      case GamePhase.River    => 5
      case GamePhase.Showdown => 5

    val communityCards =
      game.communityCards.take(visibleCards)

    val dealerCards =
      if game.phase == GamePhase.Showdown then
        game.dealerCards
      else
        Vector.empty[Card]

    val result =
      if game.phase == GamePhase.Showdown then
        Some(RoundResult.evaluate(game))
      else
        None

    val playerHand = result match
      case Some(roundResult) =>
        Some(roundResult.playerHand.rank)

      case None =>
        handAnalysis
          .evaluate(game.playerCards ++ communityCards)
          .map(hand => hand.rank)

    GameSnapshot(
      phase = game.phase,
      playerBalance = game.betting.playerBalance,
      ante = game.betting.ante,
      blind = game.betting.blind,
      playBet = game.betting.playBet,
      folded = game.betting.folded,
      playerCards = game.playerCards,
      communityCards = communityCards,
      dealerCards = dealerCards,
      playerHand = playerHand,
      dealerHand = result.map(_.dealerHand.rank),
      outcome = result.map(_.outcome),
      canStartNextRound =
        game.phase == GamePhase.Showdown &&
        game.betting.canStartNextRound
    )