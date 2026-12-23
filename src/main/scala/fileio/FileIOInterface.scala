package fileio

import data.SavedGame
import java.nio.file.{Path, Paths}
import fileio.impl.{FileIOXml, FileIOJson}

trait FileIOInterface:

  def save(game: SavedGame): Either[String, Unit]

  def load(): Either[String, SavedGame]

object FileIOInterface:

  def xml(path: Path = Paths.get("game.xml")): FileIOInterface =
    new FileIOXml(path)

  def json(path: Path = Paths.get("game.json")): FileIOInterface =
    new FileIOJson(path)
