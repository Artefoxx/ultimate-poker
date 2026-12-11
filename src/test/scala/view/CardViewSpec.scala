package view

import model.data.*

import view.impl.*

import model.*
import java.awt.Color
import javax.swing.SwingUtilities
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class CardViewSpec extends AnyWordSpec with Matchers:

  "CardView" should {

    "display all ranks and suits correctly" in
      SwingUtilities.invokeAndWait { () =>
        val view = new CardView

        val ranks = Rank.values.zip(
          Vector(
            "2",
            "3",
            "4",
            "5",
            "6",
            "7",
            "8",
            "9",
            "10",
            "J",
            "Q",
            "K",
            "A"
          )
        )

        val suits = Vector(
          Suit.Hearts  -> "♥",
          Suit.Diamond -> "♦",
          Suit.Spades  -> "♠",
          Suit.Clubs   -> "♣"
        )

        for
          (rank, rankText) <- ranks
          (suit, suitText) <- suits
        do
          view.showCard(Card(rank, suit))

          view.text shouldBe s"$rankText $suitText"
          view.background shouldBe Color.WHITE

          val expectedColor =
            if suit == Suit.Hearts || suit == Suit.Diamond then
              new Color(180, 30, 30)
            else Color.BLACK

          view.foreground shouldBe expectedColor
      }

    "display a hidden card" in
      SwingUtilities.invokeAndWait { () =>
        val view = new CardView

        view.showBack()

        view.text shouldBe "?"
        view.foreground shouldBe Color.WHITE
        view.background shouldBe new Color(35, 55, 100)
      }

    "display an empty card" in
      SwingUtilities.invokeAndWait { () =>
        val view = new CardView

        view.showEmpty()

        view.text shouldBe ""
        view.background shouldBe new Color(24, 92, 64)
      }

    "use the correct font and opacity" in
      SwingUtilities.invokeAndWait { () =>
        val view = new CardView

        view.peer.isOpaque shouldBe true
        view.font.getName shouldBe "SansSerif"
        view.font.getSize shouldBe 24
        view.font.isBold shouldBe true
      }
  }
