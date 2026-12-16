package model

import model.data.*

import model.*
import model.impl.*

import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class GameConfigSpec extends AnyWordSpec with Matchers:

  "GameConfig" should:

    "provide default settings" in:
      val config = GameConfig.default

      config.startingBalance shouldBe 1000
      config.ante shouldBe 10
      config.blind shouldBe 10
      config.maximumRoundCost shouldBe 60

    "reject invalid starting balances" in:
      GameConfig.create(0, 10) shouldBe
        Left("Starting balance must be positive")

      GameConfig.create(-100, 10) shouldBe
        Left("Starting balance must be positive")

    "reject invalid ante values" in:
      GameConfig.create(1000, 0) shouldBe
        Left("Ante must be positive")

      GameConfig.create(1000, -10) shouldBe
        Left("Ante must be positive")

    "reject insufficient starting balance" in:
      GameConfig.create(59, 10) shouldBe
        Left("Starting balance is too low for this ante")

    "accept exactly sufficient starting balance" in:
      GameConfig.create(60, 10).isRight shouldBe true

    "prevent integer overflow" in:
      GameConfig.create(Int.MaxValue, Int.MaxValue).isLeft shouldBe true

    "calculate ante for all difficulties" in:
      val expected = Vector(
        Difficulty.Easy    -> 10,
        Difficulty.Normal  -> 20,
        Difficulty.Hard    -> 50,
        Difficulty.Extreme -> 100
      )

      expected.foreach { (difficulty, ante) =>
        val config =
          GameConfig.fromDifficulty(1000, difficulty).toOption.get

        config.ante shouldBe ante
        config.blind shouldBe ante
        config.maximumRoundCost shouldBe ante * 6
      }

    "use a minimum ante of one chip" in:
      val config =
        GameConfig.fromDifficulty(10, Difficulty.Easy).toOption.get

      config.ante shouldBe 1
