package model.impl

import model.data.*

import model.*
import model.impl.*

import model.impl.strategy.SevenCardStrategy

private[model] case class RoundResult(
    playerHand: HandValue,
    dealerHand: HandValue,
    outcome: RoundOutcome
)

private[model] object RoundResult:

  def evaluate(game: GameState): RoundResult =

    require(game.phase == GamePhase.Showdown)

    val playerHand = SevenCardStrategy.evaluate(
      game.playerCards ++ game.communityCards
    )

    val dealerHand = SevenCardStrategy.evaluate(
      game.dealerCards ++ game.communityCards
    )

    val comparison = HandEvaluator.compare(
      playerHand,
      dealerHand
    )

    val outcome =
      if game.betting.folded then RoundOutcome.Folded
      else if comparison > 0 then RoundOutcome.PlayerWin
      else if comparison < 0 then RoundOutcome.DealerWin
      else RoundOutcome.Tie

    RoundResult(playerHand, dealerHand, outcome)
