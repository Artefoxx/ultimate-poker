package view

import view.impl.*

import model.GameConfig
import java.awt.FlowLayout
import javax.swing.*
import javax.swing.event.DocumentEvent
import javax.swing.text.{AbstractDocument, Element}
import SwingTestUtils.*
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers

class MainMenuSpec extends AnyWordSpec with Matchers:

  "MainMenu" should:

    "validate settings and start a configured game" in:
      SwingUtilities.invokeAndWait { () =>
        var selectedConfig: Option[GameConfig] = None

        val menu = new MainMenu(config => selectedConfig = Some(config))

        try
          val components =
            descendants(menu.peer.getContentPane)

          val fields = components.collect { case field: JTextField =>
            field
          }

          val balance = fields.find(_.getText == "1000").get
          val ante    = fields.find(_.getText == "10").get

          val difficulty = components.collectFirst { case box: JComboBox[?] =>
            box
          }.get

          val start = button(menu.peer, "Start Game")

          difficulty.setSelectedItem("Normal")

          start.isEnabled shouldBe true
          ante.isEnabled shouldBe false

          labels(menu.peer) should contain("Ante: 20")
          labels(menu.peer) should contain("Blind: 20")
          labels(menu.peer) should contain(
            "Maximum round cost: 120"
          )

          balance.setText("abc")
          start.isEnabled shouldBe false

          labels(menu.peer) should contain("Ante: -")
          labels(menu.peer) should contain("Blind: -")
          labels(menu.peer) should contain(
            "Maximum round cost: -"
          )

          balance.setText("0")
          start.isEnabled shouldBe false

          balance.setText("1000")

          difficulty.setSelectedItem("Custom")
          ante.isEnabled shouldBe true

          ante.setText("abc")
          start.isEnabled shouldBe false

          labels(menu.peer) should contain(
            "Enter a valid ante"
          )

          ante.setText("0")
          start.isEnabled shouldBe false

          ante.setText("200")
          start.isEnabled shouldBe false

          ante.setText("20")
          start.isEnabled shouldBe true

          labels(menu.peer) should contain("Ante: 20")
          labels(menu.peer) should contain("Blind: 20")
          labels(menu.peer) should contain(
            "Maximum round cost: 120"
          )

          labels(menu.peer) should contain(" ")

          start.doClick(0)

          selectedConfig.isDefined shouldBe true
          selectedConfig.get.startingBalance shouldBe 1000
          selectedConfig.get.ante shouldBe 20

        finally menu.peer.dispose()
      }

    "show hide and translate the game rules" in:
      SwingUtilities.invokeAndWait { () =>
        val menu = new MainMenu(_ => ())

        try
          val components =
            descendants(menu.peer.getContentPane)

          val rules    = button(menu.peer, "How to Play")
          val language = button(menu.peer, "DE")

          val text = components.collectFirst { case area: JTextArea =>
            area
          }.get

          language.isVisible shouldBe false

          rules.doClick(0)

          rules.getText shouldBe "Hide Rules"
          language.isVisible shouldBe true

          language.doClick(0)

          language.getText shouldBe "EN"
          text.getText should include("SPIELREGELN")

          language.doClick(0)

          language.getText shouldBe "DE"
          text.getText should include("RULES")

          rules.doClick(0)

          rules.getText shouldBe "How to Play"
          language.isVisible shouldBe false

        finally menu.peer.dispose()
      }

    "display correct initial settings" in:
      SwingUtilities.invokeAndWait { () =>
        val menu = new MainMenu(_ => ())

        try
          menu.peer.getTitle shouldBe
            "Ultimate Poker - Main Menu"

          menu.peer.isResizable shouldBe false

          val expected = Vector(
            "ULTIMATE POKER",
            "Starting balance",
            "Difficulty",
            "Custom Ante",
            "Ante: 10",
            "Blind: 10",
            "Maximum round cost: 60",
            " "
          )

          expected.foreach { value =>
            labels(menu.peer) should contain(value)
          }

          button(menu.peer, "Start Game").isEnabled shouldBe true

          button(menu.peer, "Exit Game").isEnabled shouldBe true

          button(menu.peer, "DE").isVisible shouldBe false

        finally menu.peer.dispose()
      }

    "display correct visual properties" in:
      SwingUtilities.invokeAndWait { () =>
        val menu = new MainMenu(_ => ())

        try
          val components =
            descendants(menu.peer.getContentPane)

          val title = components.collectFirst {
            case label: JLabel if label.getText == "ULTIMATE POKER" =>
              label
          }.get

          title.getFont.getName shouldBe "SansSerif"

          val rules = components.collectFirst { case area: JTextArea =>
            area
          }.get

          rules.isEditable shouldBe false
          rules.getLineWrap shouldBe true
          rules.getWrapStyleWord shouldBe true
          rules.getFont.getName shouldBe "SansSerif"

          val panels = components.collect {
            case panel: JPanel if panel.getLayout.isInstanceOf[FlowLayout] =>
              panel
          }

          panels.nonEmpty shouldBe true

          panels.foreach { panel =>
            panel.isOpaque shouldBe false
          }

        finally menu.peer.dispose()
      }

    "reject invalid settings when Start is triggered" in:
      SwingUtilities.invokeAndWait { () =>
        var started = false

        val menu = new MainMenu(_ => started = true)

        try
          val balance = descendants(menu.peer).collectFirst {
            case f: JTextField if f.getText == "1000" => f
          }.get

          balance.setText("abc")

          val start = button(menu.peer, "Start Game")

          start.isEnabled shouldBe false

          start.setEnabled(true)
          start.doClick(0)

          started shouldBe false

          labels(menu.peer) should contain(
            "Enter a valid starting balance"
          )

        finally menu.peer.dispose()
      }

    "refresh settings after a document change event" in:
      SwingUtilities.invokeAndWait { () =>
        val menu = new MainMenu(_ => ())

        try
          val balance = descendants(menu.peer).collectFirst {
            case f: JTextField if f.getText == "1000" => f
          }.get

          val document =
            balance.getDocument.asInstanceOf[AbstractDocument]

          val event = new DocumentEvent:

            override def getOffset: Int = 0

            override def getLength: Int =
              document.getLength

            override def getDocument =
              document

            override def getType =
              DocumentEvent.EventType.CHANGE

            override def getChange(
                element: Element
            ): DocumentEvent.ElementChange = null

          val listeners = document.getDocumentListeners
            .filter(_.getClass.getName.contains("MainMenu"))

          listeners.nonEmpty shouldBe true

          listeners.foreach(_.changedUpdate(event))

          button(menu.peer, "Start Game").isEnabled shouldBe true

        finally menu.peer.dispose()
      }
