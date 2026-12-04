package view

import model.*
import model.RoundTestData.*
import controller.GameController
import factory.FixedDeckGameFactory
import command.*
import java.awt.{Component, Container, Dimension}
import javax.swing.{JButton, JLabel, JComponent, SwingUtilities}
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class GraphicalUISpec extends AnyWordSpec with Matchers:

  private def descendants(c: Component): Vector[Component] =
    c match
      case container: Container =>
        Vector(c) ++
          container.getComponents.toVector.flatMap(descendants)
      case _ =>
        Vector(c)

  private def components(gui: GraphicalUI): Vector[Component] =
    descendants(gui.peer.getContentPane)

  private def button(gui: GraphicalUI, name: String): JButton =
    components(gui).collectFirst {
      case b: JButton if b.getText == name => b
    }.get

  private def label(gui: GraphicalUI, name: String): JLabel =
    components(gui).collectFirst {
      case l: JLabel if l.getText == name => l
    }.get

  private def labels(gui: GraphicalUI): Vector[String] =
    components(gui).collect { case l: JLabel =>
      l.getText
    }

  private def sectionCards(
      gui: GraphicalUI,
      name: String
  ): Vector[JLabel] =
    val section = label(gui, name).getParent.getParent

    descendants(section).collect {
      case l: JLabel if l.getPreferredSize == new Dimension(80, 110) =>
        l
    }

  private def cardTexts(
      gui: GraphicalUI,
      name: String
  ): Vector[String] =
    sectionCards(gui, name).map(_.getText)

  private def withController(controller: GameController)(
      action: (GameController, GraphicalUI) => Unit
  ): Unit =
    SwingUtilities.invokeAndWait { () =>
      val gui = new GraphicalUI(controller)

      try action(controller, gui)
      finally
        controller.remove(gui)
        gui.peer.dispose()
    }

  private def withGui(game: GameState)(
      action: (GameController, GraphicalUI) => Unit
  ): Unit =
    val factory = new FixedDeckGameFactory(
      game.playerCards ++
        game.dealerCards ++
        game.communityCards
    )

    withController(new GameController(factory))(action)

  "GraphicalUI" should {

    "display the initial game and valid buttons" in
      withGui(winningGame) { (c, gui) =>
        gui.title shouldBe "Ultimate Poker"

        labels(gui) should contain allOf (
          "Balance: 980",
          "Phase: PreFlop",
          "Ante: 10",
          "Blind: 10",
          "Play Bet: 0",
          "Folded: false",
          "Waiting for action",
          "DEALER",
          "PLAYER",
          "COMMUNITY CARDS"
        )

        button(gui, "Check").isEnabled shouldBe true
        button(gui, "Play x1").isEnabled shouldBe false
        button(gui, "Play x2").isEnabled shouldBe false
        button(gui, "Play x3").isEnabled shouldBe true
        button(gui, "Play x4").isEnabled shouldBe true
        button(gui, "Fold").isEnabled shouldBe false
        button(gui, "Next Round").isEnabled shouldBe false
      }

    "display the correct initial cards" in
      withGui(winningGame) { (c, gui) =>
        cardTexts(gui, "PLAYER") shouldBe
          Vector("K ♠", "J ♦")

        cardTexts(gui, "DEALER") shouldBe
          Vector("?", "?")

        cardTexts(gui, "COMMUNITY CARDS") shouldBe
          Vector("", "", "", "", "")
      }

    "display the correct cards and hand at Flop" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Check").doClick(0)

        c.getGameState.phase shouldBe GamePhase.Flop

        labels(gui) should contain allOf (
          "Phase: Flop",
          "PLAYER: HighCard",
          "DEALER",
          "Action completed"
        )

        cardTexts(gui, "COMMUNITY CARDS") shouldBe
          Vector("2 ♠", "5 ♥", "9 ♦", "", "")

        cardTexts(gui, "DEALER") shouldBe
          Vector("?", "?")

        cardTexts(gui, "PLAYER: HighCard") shouldBe
          Vector("K ♠", "J ♦")

        button(gui, "Check").isEnabled shouldBe true
        button(gui, "Play x1").isEnabled shouldBe false
        button(gui, "Play x2").isEnabled shouldBe true
        button(gui, "Play x3").isEnabled shouldBe false
        button(gui, "Play x4").isEnabled shouldBe false
        button(gui, "Fold").isEnabled shouldBe false
      }

    "display all community cards at River" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Check").doClick(0)
        button(gui, "Check").doClick(0)

        c.getGameState.phase shouldBe GamePhase.River

        labels(gui) should contain allOf (
          "Phase: River",
          "PLAYER: TwoPair",
          "DEALER"
        )

        cardTexts(gui, "COMMUNITY CARDS") shouldBe
          Vector("2 ♠", "5 ♥", "9 ♦", "J ♣", "K ♥")

        cardTexts(gui, "DEALER") shouldBe
          Vector("?", "?")

        button(gui, "Check").isEnabled shouldBe false
        button(gui, "Play x1").isEnabled shouldBe true
        button(gui, "Play x2").isEnabled shouldBe false
        button(gui, "Play x3").isEnabled shouldBe false
        button(gui, "Play x4").isEnabled shouldBe false
        button(gui, "Fold").isEnabled shouldBe true
      }

    "support Check and Play x1" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Check").doClick(0)
        c.getGameState.phase shouldBe GamePhase.Flop

        button(gui, "Check").doClick(0)
        c.getGameState.phase shouldBe GamePhase.River

        button(gui, "Play x1").doClick(0)
        c.getGameState.phase shouldBe GamePhase.Showdown

        labels(gui) should contain allOf (
          "PLAYER WINS!",
          "PLAYER: TwoPair",
          "DEALER: OnePair",
          "Play Bet: 10",
          "Action completed"
        )
      }

    "support Play x2" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Check").doClick(0)
        button(gui, "Play x2").doClick(0)

        c.getGameState.betting.playBet shouldBe 20
        labels(gui) should contain("Play Bet: 20")
      }

    "support Play x3" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Play x3").doClick(0)

        c.getGameState.betting.playBet shouldBe 30
        labels(gui) should contain("Play Bet: 30")
      }

    "support Play x4 and reveal all cards" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        c.getGameState.betting.playBet shouldBe 40

        labels(gui) should contain allOf (
          "Phase: Showdown",
          "Balance: 1050",
          "Play Bet: 40",
          "PLAYER WINS!",
          "PLAYER: TwoPair",
          "DEALER: OnePair",
          "Action completed"
        )

        cardTexts(gui, "PLAYER: TwoPair") shouldBe
          Vector("K ♠", "J ♦")

        cardTexts(gui, "DEALER: OnePair") shouldBe
          Vector("9 ♥", "7 ♣")

        cardTexts(gui, "COMMUNITY CARDS") shouldBe
          Vector("2 ♠", "5 ♥", "9 ♦", "J ♣", "K ♥")

        Vector(
          "Check",
          "Play x1",
          "Play x2",
          "Play x3",
          "Play x4",
          "Fold"
        ).foreach { name =>
          button(gui, name).isEnabled shouldBe false
        }

        button(gui, "Next Round").isEnabled shouldBe true
      }

    "display a dealer victory" in
      withGui(losingGame) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        labels(gui) should contain allOf (
          "DEALER WINS!",
          "Balance: 940",
          "DEALER: TwoPair",
          "PLAYER: OnePair"
        )
      }

    "display a tie" in
      withGui(tieGame) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        labels(gui) should contain allOf (
          "TIE!",
          "Balance: 1000"
        )
      }

    "display a folded player" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Check").doClick(0)
        button(gui, "Check").doClick(0)
        button(gui, "Fold").doClick(0)

        c.getGameState.betting.folded shouldBe true

        labels(gui) should contain allOf (
          "PLAYER FOLDED",
          "Folded: true",
          "Balance: 980"
        )
      }

    "start the next round and clear the result" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        val resultLabel = label(gui, "PLAYER WINS!")

        button(gui, "Check").isEnabled shouldBe false
        button(gui, "Next Round").isEnabled shouldBe true

        button(gui, "Next Round").doClick(0)

        c.getGameState.phase shouldBe GamePhase.PreFlop

        resultLabel.getText shouldBe ""

        labels(gui) should contain allOf (
          "DEALER",
          "PLAYER",
          "Phase: PreFlop",
          "Balance: 1030",
          "Play Bet: 0",
          "Folded: false"
        )

        cardTexts(gui, "DEALER") shouldBe
          Vector("?", "?")

        cardTexts(gui, "COMMUNITY CARDS") shouldBe
          Vector("", "", "", "", "")

        button(gui, "Next Round").isEnabled shouldBe false
      }

    "display an error for a rejected action" in
      withGui(winningGame) { (c, gui) =>
        val invalidButton = button(gui, "Play x1")

        invalidButton.setEnabled(true)
        invalidButton.doClick(0)

        labels(gui) should contain(
          "Action is not allowed in this phase"
        )

        c.getGameState.phase shouldBe GamePhase.PreFlop
      }

    "update after undo and redo in the controller" in
      withGui(winningGame) { (c, gui) =>
        c.executeCommand(PlayCommand(4))

        val resultLabel = label(gui, "PLAYER WINS!")

        c.undo()
        resultLabel.getText shouldBe ""

        labels(gui) should contain allOf (
          "Balance: 980",
          "DEALER",
          "PLAYER"
        )

        c.redo()
        resultLabel.getText shouldBe "PLAYER WINS!"
      }

    "enable the next round with exactly sufficient balance" in {
      val factory = new FixedDeckGameFactory(
        winningGame.playerCards ++
          winningGame.dealerCards ++
          winningGame.communityCards
      ):
        override def newGame(): GameState =
          winningGame.copy(
            betting = winningGame.betting.copy(
              playerBalance = 30
            )
          )

      withController(new GameController(factory)) { (c, gui) =>
        button(gui, "Next Round").isEnabled shouldBe true
      }
    }

    "disable the next round with insufficient balance" in {
      val factory = new FixedDeckGameFactory(
        winningGame.playerCards ++
          winningGame.dealerCards ++
          winningGame.communityCards
      ):
        override def newGame(): GameState =
          winningGame.copy(
            betting = winningGame.betting.copy(
              playerBalance = 29
            )
          )

      withController(new GameController(factory)) { (c, gui) =>
        button(gui, "Next Round").isEnabled shouldBe false
      }
    }

    "use transparent card section panels" in
      withGui(winningGame) { (c, gui) =>
        Vector(
          "DEALER",
          "PLAYER",
          "COMMUNITY CARDS"
        ).foreach { name =>
          val titlePanel =
            label(gui, name).getParent.asInstanceOf[JComponent]

          val sectionPanel =
            titlePanel.getParent.asInstanceOf[JComponent]

          val cardsPanel =
            sectionCards(gui, name).head.getParent.asInstanceOf[JComponent]

          titlePanel.isOpaque shouldBe false
          sectionPanel.isOpaque shouldBe false
          cardsPanel.isOpaque shouldBe false
        }
      }

    "use transparent status and result panels" in
      withGui(winningGame) { (c, gui) =>
        val statusPanel =
          label(gui, "Waiting for action").getParent.asInstanceOf[JComponent]

        statusPanel.isOpaque shouldBe false

        button(gui, "Play x4").doClick(0)

        val resultPanel =
          label(gui, "PLAYER WINS!").getParent.asInstanceOf[JComponent]

        resultPanel.isOpaque shouldBe false
      }

    "use the correct font for the round result" in
      withGui(winningGame) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        label(gui, "PLAYER WINS!").getFont.getName shouldBe "SansSerif"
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
