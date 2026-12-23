package fileio

import data.*
import java.nio.file.{Files, Path}
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class FileIOSpec extends AnyWordSpec with Matchers:

  private val game = SavedGame(
    playerCards = Vector(
      Card(Rank.Ace, Suit.Hearts),
      Card(Rank.King, Suit.Spades)
    ),
    dealerCards = Vector(
      Card(Rank.Queen, Suit.Clubs),
      Card(Rank.Jack, Suit.Diamond)
    ),
    communityCards = Vector(
      Card(Rank.Two, Suit.Hearts),
      Card(Rank.Three, Suit.Spades),
      Card(Rank.Four, Suit.Clubs),
      Card(Rank.Five, Suit.Diamond),
      Card(Rank.Six, Suit.Hearts)
    ),
    phase = GamePhase.Flop,
    playerBalance = 980,
    ante = 10,
    blind = 10,
    playBet = 0,
    folded = false
  )

  private def withTempFile(test: Path => Unit): Unit =
    val directory = Files.createTempDirectory("poker-test")
    val path      = directory.resolve("game")

    try test(path)
    finally
      Files.deleteIfExists(path)
      Files.deleteIfExists(directory)

  private val formats: Seq[(String, Path => FileIOInterface)] =
    Seq(
      "XML"  -> FileIOInterface.xml,
      "JSON" -> FileIOInterface.json
    )

  formats.foreach { case (name, create) =>
    s"$name FileIO" should {

      "save and restore the complete game" in
        withTempFile { path =>
          val fileIO = create(path)

          fileIO.save(game) shouldBe Right(())
          fileIO.load() shouldBe Right(game)
        }

      "handle a missing file" in
        withTempFile { path =>
          create(path).load().isLeft shouldBe true
        }

      "handle invalid file content" in
        withTempFile { path =>
          Files.writeString(path, "Invalid content")

          create(path).load().isLeft shouldBe true
        }

      "handle a failed save" in
        withTempFile { path =>
          create(path.getParent).save(game).isLeft shouldBe true
        }
    }
  }

  "JSON enum deserialization" should {

    "reject an unknown enum value" in
      withTempFile { path =>
        val fileIO = FileIOInterface.json(path)

        fileIO.save(game) shouldBe Right(())

        val invalid = Files
          .readString(path)
          .replace("\"Flop\"", "\"UnknownPhase\"")

        Files.writeString(path, invalid)

        fileIO.load().isLeft shouldBe true
      }

    "reject a non-string enum value" in
      withTempFile { path =>
        val fileIO = FileIOInterface.json(path)

        fileIO.save(game) shouldBe Right(())

        val invalid = Files
          .readString(path)
          .replace("\"Flop\"", "42")

        Files.writeString(path, invalid)

        fileIO.load().isLeft shouldBe true
      }
  }
