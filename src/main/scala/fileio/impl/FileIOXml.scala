package fileio.impl

import data.*
import fileio.FileIOInterface

import java.nio.file.Path
import scala.util.Try
import scala.xml.{Elem, Node, XML}

private[fileio] class FileIOXml(path: Path) extends FileIOInterface:

  private def cardToXml(card: Card): Elem =
    <card>
      <rank>{card.rank.toString}</rank>
      <suit>{card.suit.toString}</suit>
    </card>

  private def cardFromXml(node: Node): Card =
    Card(
      Rank.valueOf((node \ "rank").text),
      Suit.valueOf((node \ "suit").text)
    )

  private def toXml(game: SavedGame): Elem =
    <game>
      <phase>{game.phase.toString}</phase>
      <playerBalance>{game.playerBalance}</playerBalance>
      <ante>{game.ante}</ante>
      <blind>{game.blind}</blind>
      <playBet>{game.playBet}</playBet>
      <folded>{game.folded}</folded>
      <playerCards>
        {game.playerCards.map(cardToXml)}
      </playerCards>
      <dealerCards>
        {game.dealerCards.map(cardToXml)}
      </dealerCards>
      <communityCards>
        {game.communityCards.map(cardToXml)}
      </communityCards>
    </game>

  private def fromXml(node: Node): SavedGame =
    SavedGame(
      playerCards = (node \ "playerCards" \ "card").map(cardFromXml).toVector,
      dealerCards = (node \ "dealerCards" \ "card").map(cardFromXml).toVector,
      communityCards =
        (node \ "communityCards" \ "card").map(cardFromXml).toVector,
      phase = GamePhase.valueOf((node \ "phase").text),
      playerBalance = (node \ "playerBalance").text.toInt,
      ante = (node \ "ante").text.toInt,
      blind = (node \ "blind").text.toInt,
      playBet = (node \ "playBet").text.toInt,
      folded = (node \ "folded").text.toBoolean
    )

  override def save(game: SavedGame): Either[String, Unit] =
    Try {
      XML.save(path.toString, toXml(game), "UTF-8", xmlDecl = true)
    }.toEither.left.map(_.getMessage)

  override def load(): Either[String, SavedGame] =
    Try {
      fromXml(XML.loadFile(path.toFile))
    }.toEither.left.map(_.getMessage)
