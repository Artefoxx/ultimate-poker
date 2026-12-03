package model

import strategy.SevenCardStrategy

case class RoundResult(
    playerHand: HandValue,
    dealerHand: HandValue,
    outcome: RoundOutcome
)

object RoundResult: 
    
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
            if game.betting.folded then 
                RoundOutcome.Folded
            else if comparison > 0 then 
                RoundOutcome.PlayerWin
            else if comparison < 0 then 
                RoundOutcome.DealerWin
            else 
                RoundOutcome.Tie

        RoundResult(playerHand, dealerHand, outcome)