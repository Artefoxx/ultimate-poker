package view

import data.*

import view.impl.*

import model.*
import model.TestModelFactory.*
import controller.ControllerInterface
import java.awt.{Component, Dimension}
import SwingTestUtils.descendants
import javax.swing.{
  JButton,
  JLabel,
  JComponent,
  SwingUtilities,
  JDialog,
  JOptionPane,
  Timer
}
import org.scalamock.scalatest.MockFactory
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class GraphicalUISpec extends AnyWordSpec with Matchers with MockFactory:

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

  private def withController(controller: ControllerInterface)(
      action: (ControllerInterface, GraphicalUI) => Unit
  ): Unit =
    SwingUtilities.invokeAndWait { () =>
      val gui = new GraphicalUI(controller)

      try action(controller, gui)
      finally
        controller.remove(gui)
        gui.peer.dispose()
    }

  private def withGui(deck: Vector[Card])(
      action: (ControllerInterface, GraphicalUI) => Unit
  ): Unit =
    withController(
      ControllerInterface.create(fixedDeck(deck))
    )(action)

  private def confirmMenu(
      gui: GraphicalUI,
      answer: Int
  ): Unit =
    var confirmed = false
    val timer     = new Timer(25, null)

    timer.addActionListener { _ =>
      gui.peer.getOwnedWindows.toVector
        .filter(_.isShowing)
        .flatMap(descendants)
        .collectFirst { case pane: JOptionPane =>
          pane
        }
        .foreach { pane =>
          timer.stop()
          confirmed = true
          pane.setValue(Integer.valueOf(answer))
        }
    }

    val timeout =
      new Timer(5000, _ => gui.peer.getOwnedWindows.foreach(_.dispose()))

    timeout.setRepeats(false)

    timer.start()
    timeout.start()

    try
      button(gui, "<- Main Menu").doClick(0)
      confirmed shouldBe true
    finally
      timer.stop()
      timeout.stop()

  "GraphicalUI" should {

    "support Save and Load buttons" in {
      val path = java.nio.file.Files.createTempFile(
        "poker-gui-test",
        ".json"
      )

      try
        val fileIO = fileio.FileIOInterface.json(path)

        val controller = ControllerInterface.create(
          ModelInterface.create(fileIO = fileIO)
        )

        withController(controller) { (c, gui) =>
          val saved = c.getGameSnapshot

          button(gui, "Save").doClick(0)

          button(gui, "Check").doClick(0)
          c.getGameSnapshot.phase shouldBe GamePhase.Flop

          button(gui, "Load").doClick(0)

          c.getGameSnapshot shouldBe saved
          labels(gui) should contain("Phase: PreFlop")
          labels(gui) should contain("Action completed")
        }
      finally java.nio.file.Files.deleteIfExists(path)
    }

    "display the initial game and valid buttons" in
      withGui(winningDeck) { (c, gui) =>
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
      withGui(winningDeck) { (c, gui) =>
        cardTexts(gui, "PLAYER") shouldBe
          Vector("K ♠", "J ♦")

        cardTexts(gui, "DEALER") shouldBe
          Vector("?", "?")

        cardTexts(gui, "COMMUNITY CARDS") shouldBe
          Vector("", "", "", "", "")
      }

    "display the correct cards and hand at Flop" in
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Check").doClick(0)

        c.getGameSnapshot.phase shouldBe GamePhase.Flop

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
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Check").doClick(0)
        button(gui, "Check").doClick(0)

        c.getGameSnapshot.phase shouldBe GamePhase.River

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
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Check").doClick(0)
        c.getGameSnapshot.phase shouldBe GamePhase.Flop

        button(gui, "Check").doClick(0)
        c.getGameSnapshot.phase shouldBe GamePhase.River

        button(gui, "Play x1").doClick(0)
        c.getGameSnapshot.phase shouldBe GamePhase.Showdown

        labels(gui) should contain allOf (
          "PLAYER WINS",
          "PLAYER: TwoPair",
          "DEALER: OnePair",
          "Play Bet: 10",
          "Action completed"
        )
      }

    "support Play x2" in
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Check").doClick(0)
        button(gui, "Play x2").doClick(0)

        c.getGameSnapshot.playBet shouldBe 20
        labels(gui) should contain("Play Bet: 20")
      }

    "support Play x3" in
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Play x3").doClick(0)

        c.getGameSnapshot.playBet shouldBe 30
        labels(gui) should contain("Play Bet: 30")
      }

    "support Play x4 and reveal all cards" in
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        c.getGameSnapshot.playBet shouldBe 40

        labels(gui) should contain allOf (
          "Phase: Showdown",
          "Balance: 1050",
          "Play Bet: 40",
          "PLAYER WINS",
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
      withGui(losingDeck) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        labels(gui) should contain allOf (
          "DEALER WINS",
          "Balance: 940",
          "DEALER: TwoPair",
          "PLAYER: OnePair"
        )
      }

    "display a tie" in
      withGui(tieDeck) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        labels(gui) should contain allOf (
          "TIE",
          "Balance: 1000"
        )
      }

    "display a folded player" in
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Check").doClick(0)
        button(gui, "Check").doClick(0)
        button(gui, "Fold").doClick(0)

        c.getGameSnapshot.folded shouldBe true

        labels(gui) should contain allOf (
          "PLAYER FOLDED",
          "Folded: true",
          "Balance: 980"
        )
      }

    "start the next round and clear the result" in
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Play x4").doClick(0)

        val resultLabel = label(gui, "PLAYER WINS")

        button(gui, "Check").isEnabled shouldBe false
        button(gui, "Next Round").isEnabled shouldBe true

        button(gui, "Next Round").doClick(0)

        c.getGameSnapshot.phase shouldBe GamePhase.PreFlop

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
      withGui(winningDeck) { (c, gui) =>
        val invalidButton = button(gui, "Play x1")

        invalidButton.setEnabled(true)
        invalidButton.doClick(0)

        labels(gui) should contain(
          "Action is not allowed in this phase"
        )

        c.getGameSnapshot.phase shouldBe GamePhase.PreFlop
      }

    "update after undo and redo in the controller" in
      withGui(winningDeck) { (c, gui) =>
        c.play(4)

        val resultLabel = label(gui, "PLAYER WINS")

        c.undo()
        resultLabel.getText shouldBe ""

        labels(gui) should contain allOf (
          "Balance: 980",
          "DEALER",
          "PLAYER"
        )

        c.redo()
        resultLabel.getText shouldBe "PLAYER WINS"
      }

    "enable the next round with exactly sufficient balance" in
      withController(
        ControllerInterface.create(
          showdownWithBalance(30)
        )
      ) { (c, gui) =>
        button(gui, "Next Round").isEnabled shouldBe true
      }

    "disable the next round with insufficient balance" in
      withController(
        ControllerInterface.create(
          showdownWithBalance(29)
        )
      ) { (c, gui) =>
        button(gui, "Next Round").isEnabled shouldBe false
        labels(gui).exists(_.endsWith(" -- GAME OVER")) shouldBe true
      }

    "display the correct confirmation dialog when returning to the menu" in
      withGui(winningDeck) { (c, gui) =>
        var confirmation: Option[(String, String)] = None

        val timer = new Timer(25, null)
        timer.addActionListener { _ =>
          gui.peer.getOwnedWindows.toVector
            .collect {
              case dialog: JDialog if dialog.isShowing => dialog
            }
            .foreach { dialog =>
              descendants(dialog)
                .collectFirst { case pane: JOptionPane =>
                  pane
                }
                .foreach { pane =>
                  timer.stop()
                  confirmation = Some(
                    (dialog.getTitle, String.valueOf(pane.getMessage))
                  )
                  pane.setValue(Integer.valueOf(JOptionPane.NO_OPTION))
                }
            }
        }

        val timeout =
          new Timer(5000, _ => gui.peer.getOwnedWindows.foreach(_.dispose()))
        timeout.setRepeats(false)

        try
          gui.open()
          timer.start()
          timeout.start()

          button(gui, "<- Main Menu").doClick(0)

          confirmation shouldBe Some(
            (
              "Return to Main Menu",
              "Your current game will be lost. Return to main menu?"
            )
          )
          gui.peer.isDisplayable shouldBe true

        finally
          timer.stop()
          timeout.stop()
      }

    "use transparent card section panels" in
      withGui(winningDeck) { (c, gui) =>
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
      withGui(winningDeck) { (c, gui) =>
        val statusPanel =
          label(gui, "Waiting for action").getParent.asInstanceOf[JComponent]

        statusPanel.isOpaque shouldBe false

        button(gui, "Play x4").doClick(0)

        val resultPanel =
          label(gui, "PLAYER WINS").getParent.asInstanceOf[JComponent]

        resultPanel.isOpaque shouldBe false
      }

    "use the correct font for the round result" in
      withGui(winningDeck) { (c, gui) =>
        button(gui, "Play x4").doClick(0)
        label(gui, "PLAYER WINS").getFont.getName should be("SansSerif")
      }

    "use the correct font and opacity" in
      SwingUtilities.invokeAndWait { () =>
        val view = new CardView

        view.peer.isOpaque shouldBe true
        view.font.getName shouldBe "SansSerif"
        view.font.getSize shouldBe 24
        view.font.isBold shouldBe true
      }

    "support Undo and Redo buttons" in:
      SwingUtilities.invokeAndWait { () =>
        val controller =
          ControllerInterface.create(fixedDeck(winningDeck))

        val gui = new GraphicalUI(controller)

        try
          button(gui, "Play x4").doClick(0)

          controller.getGameSnapshot.phase shouldBe
            GamePhase.Showdown

          button(gui, "Undo").doClick(0)

          controller.getGameSnapshot.phase shouldBe
            GamePhase.PreFlop

          button(gui, "Redo").doClick(0)

          controller.getGameSnapshot.phase shouldBe
            GamePhase.Showdown

        finally
          controller.remove(gui)
          gui.peer.dispose()
      }

    "cancel or confirm returning to the main menu" in:
      SwingUtilities.invokeAndWait { () =>
        val controller =
          ControllerInterface.create(ModelInterface.create())

        var returned = false

        val gui = new GraphicalUI(
          controller,
          () => returned = true
        )

        try
          gui.open()

          confirmMenu(gui, JOptionPane.NO_OPTION)

          returned shouldBe false
          gui.peer.isDisplayable shouldBe true

          confirmMenu(gui, JOptionPane.YES_OPTION)

          returned shouldBe true
          gui.peer.isDisplayable shouldBe false

        finally
          controller.remove(gui)
          gui.peer.dispose()
      }

    "support the default constructor callback" in:
      SwingUtilities.invokeAndWait { () =>
        val controller =
          ControllerInterface.create(ModelInterface.create())

        val gui = new GraphicalUI(controller)

        try
          gui.open()
          confirmMenu(gui, JOptionPane.YES_OPTION)

          gui.peer.isDisplayable shouldBe false

        finally gui.peer.dispose()
      }

    "handle a missing round outcome" in:
      SwingUtilities.invokeAndWait { () =>
        val controller = mock[ControllerInterface]

        val snapshot = winningSnapshot.copy(
          outcome = None,
          canStartNextRound = true
        )

        controller.add.expects(*).once()

        (() => controller.getGameSnapshot)
          .expects()
          .returns(snapshot)
          .once()

        (() => controller.canCheck)
          .expects()
          .returns(false)
          .once()

        (() => controller.canFold)
          .expects()
          .returns(false)
          .once()

        controller.canPlay
          .expects(*)
          .returns(false)
          .repeat(4)

        val gui = new GraphicalUI(controller)

        try
          labels(gui) should not contain "PLAYER WINS"
          labels(gui) should contain("")

        finally gui.peer.dispose()
      }
  }

  "ViewInterface" should:

    "create a graphical view with the default callback" in:
      SwingUtilities.invokeAndWait { () =>
        val controller =
          ControllerInterface.create(ModelInterface.create())

        val gui = ViewInterface
          .createGraphical(controller)
          .asInstanceOf[GraphicalUI]

        try
          gui.open()
          confirmMenu(gui, JOptionPane.YES_OPTION)

          gui.peer.isDisplayable shouldBe false

        finally gui.peer.dispose()
      }
