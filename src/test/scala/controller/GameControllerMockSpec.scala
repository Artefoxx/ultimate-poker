package controller

import data.*

import controller.impl.*

import model.*
import observer.Observer
import org.scalamock.scalatest.MockFactory
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class GameControllerMockSpec extends AnyWordSpec with Matchers with MockFactory:

  "GameController" should:

    "delegate Check to the model" in:
      val model      = mock[ModelInterface]
      val controller = ControllerInterface.create(model)

      model.execute
        .expects(GameAction.Check)
        .returns(Right(()))
        .once()

      controller.check() shouldBe Right(())

    "delegate Play to the model" in:
      val model      = mock[ModelInterface]
      val controller = ControllerInterface.create(model)

      model.execute
        .expects(GameAction.Play(4))
        .returns(Right(()))
        .once()

      controller.play(4) shouldBe Right(())

    "notify observers after successful execution" in:
      val model      = mock[ModelInterface]
      val observer   = mock[Observer]
      val controller = ControllerInterface.create(model)

      controller.add(observer)

      model.execute
        .expects(GameAction.Check)
        .returns(Right(()))
        .once()

      (() => observer.update()).expects().once()

      controller.check() shouldBe Right(())

    "not notify observers after failed execution" in:
      val model      = mock[ModelInterface]
      val observer   = mock[Observer]
      val controller = ControllerInterface.create(model)

      controller.add(observer)

      model.execute
        .expects(GameAction.Fold)
        .returns(Left("Invalid action"))
        .once()

      (() => observer.update()).expects().never()

      controller.fold() shouldBe Left("Invalid action")

    "delegate save to the model" in:
      val model      = mock[ModelInterface]
      val controller = ControllerInterface.create(model)

      (() => model.save())
        .expects()
        .returns(Right(()))
        .once()

      controller.executeInput("save") shouldBe Right(())

    "notify observers after successful loading" in:
      val model      = mock[ModelInterface]
      val observer   = mock[Observer]
      val controller = ControllerInterface.create(model)

      controller.add(observer)

      (() => model.load())
        .expects()
        .returns(Right(()))
        .once()

      (() => observer.update()).expects().once()

      controller.executeInput("load") shouldBe Right(())

    "not notify observers after failed loading" in:
      val model      = mock[ModelInterface]
      val observer   = mock[Observer]
      val controller = ControllerInterface.create(model)

      controller.add(observer)

      (() => model.load())
        .expects()
        .returns(Left("Load failed"))
        .once()

      (() => observer.update()).expects().never()

      controller.load() shouldBe Left("Load failed")
