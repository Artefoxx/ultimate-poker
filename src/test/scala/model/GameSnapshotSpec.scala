package model

import model.data.*

import model.*
import model.impl.*

import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers
import model.TestModelFactory.*

class GameSnapshotSpec extends AnyWordSpec with Matchers:

  "GameSnapshot" should:

    "hide dealer information before Showdown" in:

      val phases = Vector(
        GamePhase.PreFlop,
        GamePhase.Flop,
        GamePhase.River
      )

      phases.foreach { phase =>
        val game = snapshot(phase)

        game.dealerCards shouldBe empty
        game.dealerHand shouldBe None
        game.outcome shouldBe None
        game.canStartNextRound shouldBe false
      }

    "reveal dealer information during Showdown" in:

      val game = winningSnapshot

      game.phase shouldBe GamePhase.Showdown
      game.dealerCards.size shouldBe 2
      game.dealerHand shouldBe Some(HandRank.OnePair)
      game.playerHand shouldBe Some(HandRank.TwoPair)
      game.outcome shouldBe Some(RoundOutcome.PlayerWin)

    "reveal community cards according to the current phase" in:

      snapshot(GamePhase.PreFlop).communityCards.size shouldBe 0
      snapshot(GamePhase.Flop).communityCards.size shouldBe 3
      snapshot(GamePhase.River).communityCards.size shouldBe 5
      snapshot(GamePhase.Showdown).communityCards.size shouldBe 5
