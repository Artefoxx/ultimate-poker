
package view

import scala.swing.*
import java.awt.{Color, Font}
import model.Card

class CardView extends Label:

  preferredSize = new Dimension(80, 110)
  minimumSize = preferredSize
  maximumSize = preferredSize

  opaque = true
  horizontalAlignment = Alignment.Center

  font = new Font("SansSerif", Font.BOLD, 24)

  border = Swing.LineBorder(Color.GRAY, 2)

  private def rankSymbol(card: Card): String =
    card.rank.toString match
      case "Ace"   => "A"
      case "King"  => "K"
      case "Queen" => "Q"
      case "Jack"  => "J"
      case "Ten"   => "10"
      case "Nine"  => "9"
      case "Eight" => "8"
      case "Seven" => "7"
      case "Six"   => "6"
      case "Five"  => "5"
      case "Four"  => "4"
      case "Three" => "3"
      case "Two"   => "2"
      case other   => other

  private def suitSymbol(card: Card): String =
    card.suit.toString match
      case "Spades"  => "♠"
      case "Hearts"  => "♥"
      case "Diamond" => "♦"
      case "Clubs"   => "♣"
      case other     => other

  def showCard(card: Card): Unit =
    background = Color.WHITE

    val suit = suitSymbol(card)

    if suit == "♥" || suit == "♦" then
      foreground = new Color(180, 30, 30)
    else
      foreground = Color.BLACK

    text = s"${rankSymbol(card)} $suit"

  def showBack(): Unit =
    background = new Color(35, 55, 100)
    foreground = Color.WHITE
    text = "?"

  def showEmpty(): Unit =
    background = new Color(24, 92, 64)
    text = ""

  showEmpty()
