package model

import model.*
import model.impl.*

import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers
import RoundTestData.*

class RoundSettlementSpec extends AnyWordSpec with Matchers:

  "RoundSettlement" should {

    "pay a player victory against a qualified dealer" in {
      RoundSettlement.settle(winningGame).betting.playerBalance shouldBe 1050
    }

    "handle a qualified dealer victory" in {
      RoundSettlement.settle(losingGame).betting.playerBalance shouldBe 940
    }

    "pay a victory against an unqualified dealer" in {
      val g = game("Ks 3d", "4d 7c", "2s 5h 9d Jc Kh")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 1040
    }

    "return Ante when an unqualified dealer wins" in {
      val g = game("4d 7c", "As Qd", "2s 5h 9d Jc Kh")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 950
    }

    "return all bets after a tie" in {
      RoundSettlement.settle(tieGame).betting.playerBalance shouldBe 1000
    }

    "pay nothing after folding" in {
      val folded = winningGame.copy(
        betting = BettingState(980, 10, 10, 0, true)
      )

      RoundSettlement.settle(folded).betting.playerBalance shouldBe 980
    }

    "pay a Royal Flush bonus" in {
      val g = game("As Ks", "2h 4d", "Ts Js Qs 2d 3c")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 6050
    }

    "pay a Straight Flush bonus" in {
      val g = game("8s 9s", "2h 4d", "5s 6s 7s 2d Kh")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 1550
    }

    "pay a Four of a Kind bonus" in {
      val g = game("9d 9c", "Kd 3d", "9s 9h 2d 4c Kh")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 1150
    }

    "pay a Full House bonus" in {
      val g = game("9d 2c", "Kd 3d", "9s 9h 2d 4c Kh")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 1080
    }

    "pay a Flush bonus" in {
      val g = game("As Js", "Kh 4d", "2s 5s 9s Kd 3c")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 1065
    }

    "pay a Straight bonus" in {
      val g = game("5d 6c", "Kd 8d", "2s 3h 4d 9c Kh")

      RoundSettlement.settle(g).betting.playerBalance shouldBe 1060
    }
  }
