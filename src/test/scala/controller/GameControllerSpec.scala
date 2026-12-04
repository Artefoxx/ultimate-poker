package controller

import model.*
import command.*
import observer.Observer
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers
import factory.FixedDeckGameFactory

class GameControllerSpec extends AnyWordSpec with Matchers:

  "GameController" should {

    "start at PreFlop with initial betting state" in {
      val controller = new GameController()

      controller.getGameState.phase shouldBe GamePhase.PreFlop
      controller.getGameState.betting shouldBe BettingState.initial
    }

    "move from PreFlop to Flop after Check" in {
      val controller = new GameController()

      controller.executeCommand(CheckCommand) shouldBe Right(())

      controller.getGameState.phase shouldBe GamePhase.Flop
    }

    "reach Showdown through valid actions" in {
      val controller = new GameController()

      controller.executeCommand(CheckCommand) shouldBe Right(())
      controller.executeCommand(CheckCommand) shouldBe Right(())
      controller.executeCommand(PlayCommand(1)) shouldBe Right(())

      controller.getGameState.phase shouldBe GamePhase.Showdown
    }

    "place a Play bet and update the balance" in {
      val deck = Vector(
        Card(Rank.Ten, Suit.Clubs),
        Card(Rank.Eight, Suit.Spades),
        Card(Rank.Jack, Suit.Diamond),
        Card(Rank.Ace, Suit.Clubs),
        Card(Rank.Six, Suit.Hearts),
        Card(Rank.Jack, Suit.Hearts),
        Card(Rank.Three, Suit.Diamond),
        Card(Rank.Five, Suit.Clubs),
        Card(Rank.Four, Suit.Diamond)
      )

      val controller =
        new GameController(new FixedDeckGameFactory(deck))

      controller.executeCommand(PlayCommand(4)) shouldBe Right(())

      controller.getGameState.betting.playBet shouldBe 40
      controller.getGameState.betting.playerBalance shouldBe 940
      controller.getGameState.phase shouldBe GamePhase.Showdown

      RoundResult.evaluate(controller.getGameState).outcome shouldBe
        RoundOutcome.DealerWin
    }

    "reject an invalid action without changing the game" in {
      val controller   = new GameController()
      val originalGame = controller.getGameState

      controller.executeCommand(PlayCommand(2)) shouldBe
        Left("Action is not allowed in this phase")

      controller.getGameState shouldBe originalGame
    }

    "reject actions after Showdown" in {
      val controller = new GameController()

      controller.executeCommand(PlayCommand(3)) shouldBe Right(())

      controller.executeCommand(CheckCommand) shouldBe
        Left("Play bet has already been placed")

      controller.getGameState.phase shouldBe GamePhase.Showdown
    }

    "notify observers after a successful action" in {
      val controller  = new GameController()
      var updateCount = 0

      val observer = new Observer:
        override def update(): Unit =
          updateCount += 1

      controller.add(observer)
      controller.executeCommand(CheckCommand) shouldBe Right(())

      updateCount shouldBe 1
    }

    "not notify observers after an invalid action" in {
      val controller  = new GameController()
      var updateCount = 0

      val observer = new Observer:
        override def update(): Unit =
          updateCount += 1

      controller.add(observer)
      controller.executeCommand(PlayCommand(2)) shouldBe
        Left("Action is not allowed in this phase")

      updateCount shouldBe 0
    }

    "stop notifying removed observers" in {
      val controller  = new GameController()
      var updateCount = 0

      val observer = new Observer:
        override def update(): Unit =
          updateCount += 1

      controller.add(observer)

      controller.executeCommand(CheckCommand) shouldBe Right(())
      updateCount shouldBe 1

      controller.remove(observer)

      controller.executeCommand(CheckCommand) shouldBe Right(())
      updateCount shouldBe 1
    }

    "undo successful actions in reverse order and skip rejected actions" in {
      val controller = new GameController()
      val initial    = controller.getGameState

      controller.executeCommand(CheckCommand) shouldBe Right(())
      val flop = controller.getGameState
      controller.executeCommand(PlayCommand(2)) shouldBe Right(())
      controller.executeCommand(CheckCommand).isLeft shouldBe true

      controller.undo() shouldBe Right(())
      controller.getGameState shouldBe flop

      controller.undo() shouldBe Right(())
      controller.getGameState shouldBe initial

      controller.undo() shouldBe Left("Nothing to undo")
      controller.getGameState shouldBe initial
    }
    "reject redo when history is empty" in {
      val controller = new GameController()

      controller.redo() shouldBe Left("Nothing to redo")
    }

    "restore the game with redo" in {
      val controller = new GameController()
      val initial    = controller.getGameState

      controller.executeCommand(CheckCommand) shouldBe Right(())
      val flop = controller.getGameState

      controller.undo() shouldBe Right(())
      controller.getGameState shouldBe initial

      controller.redo() shouldBe Right(())
      controller.getGameState shouldBe flop
    }

    "clear redo history after a new action" in {
      val controller = new GameController()

      controller.executeCommand(CheckCommand) shouldBe Right(())
      controller.undo() shouldBe Right(())
      controller.executeCommand(PlayCommand(4)) shouldBe Right(())

      controller.redo() shouldBe Left("Nothing to redo")
    }

    "reject a new round before Showdown" in {
      val controller = new GameController()
      val initial    = controller.getGameState

      controller.nextRound().isLeft shouldBe true
      controller.getGameState shouldBe initial
    }

    "start a new round and preserve the balance" in {
      val controller = new GameController()

      controller.executeCommand(PlayCommand(4)) shouldBe Right(())

      val finished = controller.getGameState

      controller.nextRound() shouldBe Right(())

      val next = controller.getGameState

      next.phase shouldBe GamePhase.PreFlop
      next.betting.playerBalance shouldBe
        finished.betting.playerBalance - 20

      next.betting.playBet shouldBe 0

      controller.undo() shouldBe Right(())
      controller.getGameState shouldBe finished

      controller.redo() shouldBe Right(())
      controller.getGameState shouldBe next
    }

    "handle exceptions during command execution" in {
      val controller = new GameController(
        new FixedDeckGameFactory(Vector.empty[Card])
      )

      val initial = controller.getGameState

      controller.executeCommand(PlayCommand(4)).isLeft shouldBe true
      controller.getGameState shouldBe initial
      controller.undo() shouldBe Left("Nothing to undo")
    }

    "notify observers after undo redo and next round" in {
      val controller = new GameController()
      var updates    = 0

      controller.add(new Observer:
        override def update(): Unit = updates += 1)

      controller.executeCommand(PlayCommand(4)) shouldBe Right(())
      controller.undo() shouldBe Right(())
      controller.redo() shouldBe Right(())
      controller.nextRound() shouldBe Right(())

      updates shouldBe 4
    }
  }
