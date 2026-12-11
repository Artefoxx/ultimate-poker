package view.impl

import scala.swing.*
import java.awt.{Color, Font}
import model.{Card, Rank, Suit}

private[view] class CardView extends Label:

  preferredSize = new Dimension(80, 110)
  minimumSize = preferredSize
  maximumSize = preferredSize

  opaque = true
  horizontalAlignment = Alignment.Center

  font = new Font("SansSerif", Font.BOLD, 24)

  border = Swing.LineBorder(Color.GRAY, 2)

  private def rankSymbol(card: Card): String =
    card.rank match
      case Rank.Ace   => "A"
      case Rank.King  => "K"
      case Rank.Queen => "Q"
      case Rank.Jack  => "J"
      case Rank.Ten   => "10"
      case Rank.Nine  => "9"
      case Rank.Eight => "8"
      case Rank.Seven => "7"
      case Rank.Six   => "6"
      case Rank.Five  => "5"
      case Rank.Four  => "4"
      case Rank.Three => "3"
      case Rank.Two   => "2"

  private def suitSymbol(card: Card): String =
    card.suit match
      case Suit.Spades  => "♠"
      case Suit.Hearts  => "♥"
      case Suit.Diamond => "♦"
      case Suit.Clubs   => "♣"

  def showCard(card: Card): Unit =
    background = Color.WHITE

    val suit = suitSymbol(card)

    if suit == "♥" || suit == "♦" then foreground = new Color(180, 30, 30)
    else foreground = Color.BLACK

    text = s"${rankSymbol(card)} $suit"

  def showBack(): Unit =
    background = new Color(35, 55, 100)
    foreground = Color.WHITE
    text = "?"

  def showEmpty(): Unit =
    background = new Color(24, 92, 64)
    text = ""

  showEmpty()
