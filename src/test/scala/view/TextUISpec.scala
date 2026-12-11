package view

import model.data.*

import view.impl.*

import model.*
import controller.ControllerInterface
import model.TestModelFactory.*
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class TextUISpec extends AnyWordSpec with Matchers:

  private def capture(action: => Unit): String =
    val stream  = new java.io.ByteArrayOutputStream()
    val printer = new java.io.PrintStream(stream, true, "UTF-8")

    try
      Console.withOut(printer) {
        action
      }
      printer.flush()
      stream.toString("UTF-8")
    finally printer.close()

  private def captureOutput(game: GameSnapshot): String =
    capture {
      val controller = ControllerInterface.create(ModelInterface.create())
      val textUI     = new TextUI(controller)
      textUI.showGame(game)
    }

  private def captureUpdate(controller: ControllerInterface): String =
    capture {
      val textUI = new TextUI(controller)
      textUI.update()
    }

  private def cardText(card: Card): String =
    s"${card.rank} of ${card.suit}"

  "TextUI" should {

    "show player cards and hide community and dealer cards during PreFlop" in {
      val game   = snapshot()
      val output = captureOutput(game)

      output should include("========= Ultimate Poker =========")
      output should include("Phase: PreFlop")
      output should include("--- Player cards ---")
      output should include("--- Community cards ---")
      output should include("--- Dealer cards ---")
      output should include("Hidden")

      game.playerCards.foreach { card =>
        output should include(cardText(card))
      }

      defaultDeck.slice(4, 9).foreach { card =>
        output should not include cardText(card)
      }

      defaultDeck.slice(2, 4).foreach { card =>
        output should not include cardText(card)
      }
    }

    "show 3 community cards and hide dealer cards during Flop" in {
      val game   = snapshot(GamePhase.Flop)
      val output = captureOutput(game)

      output should include("Phase: Flop")
      output should include("Hidden")

      game.communityCards.take(3).foreach { card =>
        output should include(cardText(card))
      }

      defaultDeck.slice(7, 9).foreach { card =>
        output should not include cardText(card)
      }

      defaultDeck.slice(2, 4).foreach { card =>
        output should not include cardText(card)
      }
    }

    "show 5 community cards and hide dealer cards during River" in {
      val game   = snapshot(GamePhase.River)
      val output = captureOutput(game)

      output should include("Phase: River")
      output should include("Hidden")

      game.communityCards.foreach { card =>
        output should include(cardText(card))
      }

      defaultDeck.slice(2, 4).foreach { card =>
        output should not include cardText(card)
      }
    }

    "reveal dealer cards during Showdown" in {
      val game   = snapshot(GamePhase.Showdown)
      val output = captureOutput(game)

      output should include("Phase: Showdown")
      output should include("--- Dealer cards ---")
      output should not include "Hidden"

      game.dealerCards.foreach { card =>
        output should include(cardText(card))
      }

      game.communityCards.foreach { card =>
        output should include(cardText(card))
      }
    }

    "display the initial betting information" in {
      val game   = snapshot()
      val output = captureOutput(game)

      output should include("--- Betting ---")
      output should include("Balance: 980")
      output should include("Ante: 10")
      output should include("Blind: 10")
      output should include("Play Bet: 0")
      output should include("Folded: false")
      output should include("==================================")
    }

    "display updated betting information" in {
      val game = snapshot().copy(
        playerBalance = 940,
        ante = 10,
        blind = 10,
        playBet = 40,
        folded = false
      )

      val output = captureOutput(game)

      output should include("Balance: 940")
      output should include("Play Bet: 40")
      output should include("Folded: false")
    }

    "display folded status" in {
      val game = snapshot().copy(folded = true)

      val output = captureOutput(game)

      output should include("Folded: true")
    }

    "display the current controller state when updated" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.check() shouldBe Right(())

      val output = captureUpdate(controller)

      output should include("Phase: Flop")
      output should include("Balance: 980")
      output should include("Play Bet: 0")
    }

    "not evaluate the player hand during PreFlop" in {
      val game   = snapshot()
      val output = captureOutput(game)

      output should include("Player hand: Not available yet")
    }

    "evaluate the player hand using only visible cards" in {
      val deck = Vector(
        Card(Rank.Ace, Suit.Spades),
        Card(Rank.Ace, Suit.Hearts),
        Card(Rank.Queen, Suit.Clubs),
        Card(Rank.Jack, Suit.Hearts),
        Card(Rank.King, Suit.Clubs),
        Card(Rank.Nine, Suit.Diamond),
        Card(Rank.Three, Suit.Spades),
        Card(Rank.King, Suit.Hearts),
        Card(Rank.Ace, Suit.Diamond)
      )

      val flopOutput = captureOutput(
        snapshot(GamePhase.Flop, deck)
      )

      flopOutput should include("Player hand: OnePair")

      val riverOutput = captureOutput(
        snapshot(GamePhase.River, deck)
      )

      riverOutput should include("Player hand: FullHouse")

      val showdownOutput = captureOutput(
        snapshot(GamePhase.Showdown, deck)
      )

      showdownOutput should include("Player hand: FullHouse")
    }

    "process redo and next round events" in {
      val controller = ControllerInterface.create(ModelInterface.create())
      val ui         = new TextUI(controller)

      ui.processInput("redo")
      ui.processInput("next")

      ui.processInput("play 4")
      val finished = controller.getGameSnapshot

      ui.processInput("undo")
      controller.getGameSnapshot.phase shouldBe GamePhase.PreFlop

      ui.processInput("redo")
      controller.getGameSnapshot shouldBe finished

      ui.processInput("next")
      controller.getGameSnapshot.phase shouldBe GamePhase.PreFlop
    }

    "display the complete round result during Showdown" in {
      val output = captureOutput(winningSnapshot)
      val result = output.split("--- Round result ---")(1)

      result should include("Player hand: TwoPair")
      result should include("Dealer hand: OnePair")
      result should include("Result: PlayerWin")
    }

    "not display Game Over when another round is possible" in {
      val controller = ControllerInterface.create(showdownWithBalance(30))

      controller.getGameSnapshot.phase shouldBe GamePhase.Showdown
      controller.getGameSnapshot.canStartNextRound shouldBe true

      val output = captureUpdate(controller)

      output should include("Phase: Showdown")
      output should not include "GAME OVER"
      output should not include "Not enough chips"
    }

    "display Game Over when balance is insufficient" in {
      val controller = ControllerInterface.create(showdownWithBalance(29))

      controller.getGameSnapshot.phase shouldBe GamePhase.Showdown
      controller.getGameSnapshot.canStartNextRound shouldBe false

      val output = captureUpdate(controller)

      output should include("GAME OVER")
      output should include("Not enough chips for the next round.")
    }

    "display exactly the unknown command message" in {
      val controller = ControllerInterface.create(ModelInterface.create())
      val ui         = new TextUI(controller)

      val output = capture {
        ui.processInput("invalid")
      }

      output.trim shouldBe "Unknown command"
    }

  }
