package model.impl.command

import model.data.*

import model.impl.*

import model.*
import model.RoundTestData.*
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class UndoManagerSpec extends AnyWordSpec with Matchers:

  private val initial =
    winningGame.copy(
      phase = GamePhase.PreFlop,
      betting = BettingState.initial
    )

  private val flop =
    initial.copy(phase = GamePhase.Flop)

  "UndoManager" should {

    "return None when undo history is empty" in {
      UndoManager().undo(initial) shouldBe None
    }

    "return None when redo history is empty" in {
      UndoManager().redo(initial) shouldBe None
    }

    "record a command and its previous state" in {
      val manager = UndoManager().record(CheckCommand, initial)

      manager.history shouldBe List((CheckCommand, initial))
      manager.redoHistory shouldBe Nil
    }

    "restore a previous state with undo" in {
      val manager = UndoManager().record(CheckCommand, initial)

      val (restored, updated) = manager.undo(flop).get

      restored shouldBe initial
      updated.history shouldBe Nil
      updated.redoHistory shouldBe List((CheckCommand, flop))
    }

    "restore an undone state with redo" in {
      val manager = UndoManager().record(CheckCommand, initial)

      val (_, undone)        = manager.undo(flop).get
      val (restored, redone) = undone.redo(initial).get

      restored shouldBe flop
      redone.history shouldBe List((CheckCommand, initial))
      redone.redoHistory shouldBe Nil
    }

    "clear redo history after a new command" in {
      val manager = UndoManager().record(CheckCommand, initial)

      val (_, undone) = manager.undo(flop).get

      val updated = undone.record(PlayCommand(4), initial)

      updated.redoHistory shouldBe Nil
      updated.redo(initial) shouldBe None
    }
  }
