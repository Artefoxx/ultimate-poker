package model

import data.*
import fileio.FileIOInterface

import java.nio.file.Files
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers
import org.scalamock.scalatest.MockFactory

class ModelFileIOSpec extends AnyWordSpec with Matchers with MockFactory:

  "GameModel FileIO" should {

    "restore a saved game and reset undo history" in {
      val path = Files.createTempFile("poker-test", ".json")

      try
        val fileIO = FileIOInterface.json(path)
        val model  = ModelInterface.create(fileIO = fileIO)

        model.execute(GameAction.Check) shouldBe Right(())

        val saved = model.getGameSnapshot

        model.save() shouldBe Right(())
        model.execute(GameAction.Check) shouldBe Right(())

        model.getGameSnapshot.phase shouldBe GamePhase.River

        model.load() shouldBe Right(())
        model.getGameSnapshot shouldBe saved

        model.undo() shouldBe Left("Nothing to undo")
        model.redo() shouldBe Left("Nothing to redo")
      finally Files.deleteIfExists(path)
    }

    "return an error when saving fails" in {
      val fileIO = mock[FileIOInterface]
      val model  = ModelInterface.create(fileIO = fileIO)

      fileIO.save
        .expects(*)
        .returns(Left("Save failed"))
        .once()

      model.save() shouldBe Left("Save failed")
    }

    "keep the game unchanged when loading fails" in {
      val fileIO = mock[FileIOInterface]
      val model  = ModelInterface.create(fileIO = fileIO)

      val previous = model.getGameSnapshot

      (() => fileIO.load())
        .expects()
        .returns(Left("Load failed"))
        .once()

      model.load() shouldBe Left("Load failed")
      model.getGameSnapshot shouldBe previous
    }
  }
