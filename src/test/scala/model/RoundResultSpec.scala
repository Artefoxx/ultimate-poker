package model

import model.data.*

import model.*
import model.impl.*

import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers
import RoundTestData.*

class RoundResultSpec extends AnyWordSpec with Matchers:

  "RoundResult" should {

    "detect a player victory" in {
      val result = RoundResult.evaluate(winningGame)

      result.outcome shouldBe RoundOutcome.PlayerWin
      result.playerHand.rank shouldBe HandRank.TwoPair
      result.dealerHand.rank shouldBe HandRank.OnePair
    }

    "detect a dealer victory" in {
      RoundResult.evaluate(losingGame).outcome shouldBe
        RoundOutcome.DealerWin
    }

    "detect a tie" in {
      RoundResult.evaluate(tieGame).outcome shouldBe
        RoundOutcome.Tie
    }

    "detect a folded player" in {
      val folded = winningGame.copy(
        betting = winningGame.betting.copy(folded = true)
      )

      RoundResult.evaluate(folded).outcome shouldBe
        RoundOutcome.Folded
    }

    "reject an unfinished round" in
      intercept[IllegalArgumentException] {
        RoundResult.evaluate(
          winningGame.copy(phase = GamePhase.PreFlop)
        )
      }
  }
