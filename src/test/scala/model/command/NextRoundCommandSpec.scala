package model.impl.command

import model.data.*

import model.impl.*

import model.*
import model.RoundTestData.*
import model.impl.factory.FixedDeckGameFactory
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class NextRoundCommandSpec extends AnyWordSpec with Matchers:

  private val factory = new FixedDeckGameFactory(
    winningGame.playerCards ++
      winningGame.dealerCards ++
      winningGame.communityCards
  )

  "NextRoundCommand" should {

    "start a new round and preserve the balance" in {
      val next = NextRoundCommand(factory).execute(winningGame)

      next.phase shouldBe GamePhase.PreFlop
      next.betting.playerBalance shouldBe 920
      next.betting.playBet shouldBe 0
      next.betting.folded shouldBe false
      next.playerCards shouldBe factory.newGame().playerCards
    }

    "reject an unfinished round" in {
      val error = intercept[IllegalArgumentException] {
        NextRoundCommand(factory).execute(
          winningGame.copy(phase = GamePhase.Flop)
        )
      }

      error.getMessage should include(
        "Current round is not finished"
      )
    }

    "reject insufficient balance" in {
      val game = winningGame.copy(
        betting = winningGame.betting.copy(playerBalance = 29)
      )

      val error = intercept[IllegalArgumentException] {
        NextRoundCommand(factory).execute(game)
      }

      error.getMessage should include(
        "Not enough balance for a new round"
      )
    }

    "accept exactly sufficient balance" in {
      val game = winningGame.copy(
        betting = winningGame.betting.copy(playerBalance = 30)
      )

      NextRoundCommand(factory).execute(game).betting.playerBalance shouldBe 10
    }

    "reset the folded status" in {
      val game = winningGame.copy(
        betting = winningGame.betting.copy(folded = true)
      )

      NextRoundCommand(factory).execute(game).betting.folded shouldBe false
    }
  }
