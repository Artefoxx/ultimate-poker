package fileio.impl

import data.*
import fileio.FileIOInterface

import java.nio.file.{Files, Path}
import scala.util.Try
import play.api.libs.json.*

private[fileio] class FileIOJson(path: Path) extends FileIOInterface:

  private def enumFormat[A](parse: String => A): Format[A] =
    Format(
      Reads[A] {
        case JsString(value) =>
          Try(parse(value)).fold(
            _ => JsError(s"Invalid enum value: $value"),
            result => JsSuccess(result)
          )
        case _ => JsError("Expected a string")
      },
      Writes[A](value => JsString(value.toString))
    )

  private given Format[Rank] =
    enumFormat(Rank.valueOf)

  private given Format[Suit] =
    enumFormat(Suit.valueOf)

  private given Format[GamePhase] =
    enumFormat(GamePhase.valueOf)

  private given OFormat[Card] =
    Json.format[Card]

  private given OFormat[SavedGame] =
    Json.format[SavedGame]

  override def save(game: SavedGame): Either[String, Unit] =
    Try {
      val json = Json.toJson(game)
      Files.writeString(path, Json.prettyPrint(json))
      ()
    }.toEither.left.map(_.getMessage)

  override def load(): Either[String, SavedGame] =
    Try {
      val json = Json.parse(Files.readString(path))
      json.as[SavedGame]
    }.toEither.left.map(_.getMessage)
