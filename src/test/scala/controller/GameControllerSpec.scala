package controller

import model.data.*

import controller.impl.*

import model.*
import observer.Observer
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class GameControllerSpec extends AnyWordSpec with Matchers:

  "GameController" should {

    "start at PreFlop with initial betting state" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.getGameSnapshot.phase shouldBe GamePhase.PreFlop
      controller.getGameSnapshot.playerBalance shouldBe 980
      controller.getGameSnapshot.ante shouldBe 10
      controller.getGameSnapshot.blind shouldBe 10
      controller.getGameSnapshot.playBet shouldBe 0
      controller.getGameSnapshot.folded shouldBe false
    }

    "move from PreFlop to Flop after Check" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.check() shouldBe Right(())

      controller.getGameSnapshot.phase shouldBe GamePhase.Flop
    }

    "reach Showdown through valid actions" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.check() shouldBe Right(())
      controller.check() shouldBe Right(())
      controller.play(1) shouldBe Right(())

      controller.getGameSnapshot.phase shouldBe GamePhase.Showdown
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
        ControllerInterface.create(TestModelFactory.fixedDeck(deck))

      controller.play(4) shouldBe Right(())

      controller.getGameSnapshot.playBet shouldBe 40
      controller.getGameSnapshot.playerBalance shouldBe 940
      controller.getGameSnapshot.phase shouldBe GamePhase.Showdown

      controller.getGameSnapshot.outcome shouldBe
        Some(RoundOutcome.DealerWin)
    }

    "reject an invalid action without changing the game" in {
      val controller   = ControllerInterface.create(ModelInterface.create())
      val originalGame = controller.getGameSnapshot

      controller.play(2) shouldBe
        Left("Action is not allowed in this phase")

      controller.getGameSnapshot shouldBe originalGame
    }

    "reject actions after Showdown" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.play(3) shouldBe Right(())

      controller.check() shouldBe
        Left("Play bet has already been placed")

      controller.getGameSnapshot.phase shouldBe GamePhase.Showdown
    }

    "notify observers after a successful action" in {
      val controller  = ControllerInterface.create(ModelInterface.create())
      var updateCount = 0

      val observer = new Observer:
        override def update(): Unit =
          updateCount += 1

      controller.add(observer)
      controller.check() shouldBe Right(())

      updateCount shouldBe 1
    }

    "not notify observers after an invalid action" in {
      val controller  = ControllerInterface.create(ModelInterface.create())
      var updateCount = 0

      val observer = new Observer:
        override def update(): Unit =
          updateCount += 1

      controller.add(observer)
      controller.play(2) shouldBe
        Left("Action is not allowed in this phase")

      updateCount shouldBe 0
    }

    "stop notifying removed observers" in {
      val controller  = ControllerInterface.create(ModelInterface.create())
      var updateCount = 0

      val observer = new Observer:
        override def update(): Unit =
          updateCount += 1

      controller.add(observer)

      controller.check() shouldBe Right(())
      updateCount shouldBe 1

      controller.remove(observer)

      controller.check() shouldBe Right(())
      updateCount shouldBe 1
    }

    "undo successful actions in reverse order and skip rejected actions" in {
      val controller = ControllerInterface.create(ModelInterface.create())
      val initial    = controller.getGameSnapshot

      controller.check() shouldBe Right(())
      val flop = controller.getGameSnapshot
      controller.play(2) shouldBe Right(())
      controller.check().isLeft shouldBe true

      controller.undo() shouldBe Right(())
      controller.getGameSnapshot shouldBe flop

      controller.undo() shouldBe Right(())
      controller.getGameSnapshot shouldBe initial

      controller.undo() shouldBe Left("Nothing to undo")
      controller.getGameSnapshot shouldBe initial
    }
    "reject redo when history is empty" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.redo() shouldBe Left("Nothing to redo")
    }

    "restore the game with redo" in {
      val controller = ControllerInterface.create(ModelInterface.create())
      val initial    = controller.getGameSnapshot

      controller.check() shouldBe Right(())
      val flop = controller.getGameSnapshot

      controller.undo() shouldBe Right(())
      controller.getGameSnapshot shouldBe initial

      controller.redo() shouldBe Right(())
      controller.getGameSnapshot shouldBe flop
    }

    "clear redo history after a new action" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.check() shouldBe Right(())
      controller.undo() shouldBe Right(())
      controller.play(4) shouldBe Right(())

      controller.redo() shouldBe Left("Nothing to redo")
    }

    "reject a new round before Showdown" in {
      val controller = ControllerInterface.create(ModelInterface.create())
      val initial    = controller.getGameSnapshot

      controller.nextRound().isLeft shouldBe true
      controller.getGameSnapshot shouldBe initial
    }

    "start a new round and preserve the balance" in {
      val controller = ControllerInterface.create(ModelInterface.create())

      controller.play(4) shouldBe Right(())

      val finished = controller.getGameSnapshot

      controller.nextRound() shouldBe Right(())

      val next = controller.getGameSnapshot

      next.phase shouldBe GamePhase.PreFlop
      next.playerBalance shouldBe
        finished.playerBalance - 20

      next.playBet shouldBe 0

      controller.undo() shouldBe Right(())
      controller.getGameSnapshot shouldBe finished

      controller.redo() shouldBe Right(())
      controller.getGameSnapshot shouldBe next
    }

    "handle exceptions during command execution" in {
      val controller = ControllerInterface.create(
        TestModelFactory.fixedDeck(Vector.empty[Card])
      )

      val initial = controller.getGameSnapshot

      controller.play(4).isLeft shouldBe true
      controller.getGameSnapshot shouldBe initial
      controller.undo() shouldBe Left("Nothing to undo")
    }

    "notify observers after undo redo and next round" in {
      val controller = ControllerInterface.create(ModelInterface.create())
      var updates    = 0

      controller.add(new Observer:
        override def update(): Unit = updates += 1)

      controller.play(4) shouldBe Right(())
      controller.undo() shouldBe Right(())
      controller.redo() shouldBe Right(())
      controller.nextRound() shouldBe Right(())

      updates shouldBe 4
    }
  }
