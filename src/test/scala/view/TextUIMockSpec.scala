package view

import view.impl.*

import controller.ControllerInterface
import model.TestModelFactory
import org.scalamock.scalatest.MockFactory
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class TextUIMockSpec extends AnyWordSpec with Matchers with MockFactory:

  "TextUI" should:

    "delegate normalized input to the controller" in:
      val controller = mock[ControllerInterface]
      val ui         = ViewInterface.createText(controller)

      controller.executeInput
        .expects("check")
        .returns(Right(()))
        .once()

      ui.processInput(" CHECK ")

    "delegate play input to the controller" in:
      val controller = mock[ControllerInterface]
      val ui         = ViewInterface.createText(controller)

      controller.executeInput
        .expects("play 4")
        .returns(Right(()))
        .once()

      ui.processInput("play 4")

    "delegate undo redo and next round" in:
      val controller = mock[ControllerInterface]
      val ui         = ViewInterface.createText(controller)

      (() => controller.undo())
        .expects()
        .returns(Right(()))
        .once()

      (() => controller.redo())
        .expects()
        .returns(Right(()))
        .once()

      (() => controller.nextRound())
        .expects()
        .returns(Right(()))
        .once()

      ui.processInput("undo")
      ui.processInput("redo")
      ui.processInput("next")

    "display the snapshot provided by the controller" in:
      val controller = mock[ControllerInterface]
      val ui         = ViewInterface.createText(controller)

      (() => controller.getGameSnapshot)
        .expects()
        .returns(TestModelFactory.snapshot())
        .once()

      val output = new java.io.ByteArrayOutputStream()

      Console.withOut(output) {
        ui.update()
      }

      output.toString("UTF-8") should include("Phase: PreFlop")
      output.toString("UTF-8") should include("Balance: 980")

    "handle an unknown command" in:
      val controller = mock[ControllerInterface]
      val ui         = ViewInterface.createText(controller)

      controller.executeInput
        .expects("invalid")
        .returns(Left("Unknown command"))
        .once()

      val output = new java.io.ByteArrayOutputStream()

      Console.withOut(output) {
        ui.processInput("invalid")
      }

      output.toString("UTF-8") should include("Unknown command")
