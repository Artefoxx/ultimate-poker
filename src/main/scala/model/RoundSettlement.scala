package model

object RoundSettlement:

    def settle(game: GameState): GameState = 
        val result = RoundResult.evaluate(game)
        val betting = game.betting 

        val dealerQualified = 
            result.dealerHand.rank.ordinal >= HandRank.OnePair.ordinal

        val payout = result.outcome match
            
            case RoundOutcome.Folded =>
                0

            case RoundOutcome.Tie =>
                betting.ante + betting.blind + betting.playBet

            case RoundOutcome.DealerWin => 
                if dealerQualified then 0
                else betting.ante

            case RoundOutcome.PlayerWin =>
                val antePayout =
                    if dealerQualified then betting.ante * 2
                    else betting.ante

                val playPayout = betting.playBet * 2

                val blindPayout = betting.blind + blindProfit(result.playerHand, betting.blind)

                antePayout + playPayout + blindPayout

        val updatedBetting = betting.copy(
            playerBalance = betting.playerBalance + payout
        )        

        game.copy(betting = updatedBetting)

    private def blindProfit(hand: HandValue, blind: Int): Int = 
        hand.rank match
            
            case HandRank.StraightFlush =>
                if hand.kickers.head == 14 then blind * 500
                else blind * 50
            
            case HandRank.FourOfAKind => blind * 10
            case HandRank.FullHouse => blind * 3
            case HandRank.Flush => blind * 3 / 2
            case HandRank.Straight => blind

            case _ => 0
        
