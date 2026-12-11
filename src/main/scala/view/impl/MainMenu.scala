package view.impl

import view.*

import scala.swing.*
import scala.swing.event.{ButtonClicked, SelectionChanged}
import model.{Difficulty, GameConfig}
import java.awt.{Color, Font}
import javax.swing.event.{DocumentEvent, DocumentListener}

private[view] class MainMenu(onStart: GameConfig => Unit)
    extends MainFrame
    with WindowViewInterface:

  title = "Ultimate Poker - Main Menu"
  preferredSize = new Dimension(560, 480)
  resizable = false

  private val backgroundColor = new Color(17, 29, 23)
  private val tableColor      = new Color(33, 77, 54)
  private val textColor       = new Color(235, 230, 215)
  private val goldColor       = new Color(200, 170, 110)

  private val balanceField = new TextField("1000", 10)

  private val difficultyBox = new ComboBox(
    Difficulty.values.map(_.toString).toSeq :+ "Custom"
  )

  private val customAnteField = new TextField("10", 10)

  private val anteLabel        = new Label()
  private val blindLabel       = new Label()
  private val maximumCostLabel = new Label()
  private val errorLabel       = new Label(" ")

  private val startButton = new Button("Start Game")
  private val exitButton  = new Button("Exit Game")

  private val titleLabel = new Label("ULTIMATE POKER")

  private val rulesButton         = new Button("How to Play")
  private val rulesLanguageButton = new Button("DE")

  private var rulesInGerman = false

  private val rulesText = new TextArea:

    text = GameRules.english
    editable = false

    background = tableColor
    foreground = textColor

    font = new Font("SansSerif", Font.PLAIN, 14)

    lineWrap = true
    wordWrap = true

  private val rulesPanel = new ScrollPane(rulesText):

    preferredSize = new Dimension(490, 250)

    visible = false

  rulesLanguageButton.visible = false

  titleLabel.foreground = goldColor
  titleLabel.font = new Font("SansSerif", Font.BOLD, 32)

  errorLabel.foreground = new Color(255, 120, 120)

  private def createLabel(value: String): Label =
    val label = new Label(value)
    label.foreground = textColor
    label

  private val settingsPanel = new GridPanel(3, 2):

    background = tableColor
    border = Swing.EmptyBorder(20, 20, 20, 20)

    hGap = 15
    vGap = 15

    contents += createLabel("Starting balance")
    contents += balanceField

    contents += createLabel("Difficulty")
    contents += difficultyBox

    contents += createLabel("Custom Ante")
    contents += customAnteField

  private val previewPanel = new BoxPanel(Orientation.Vertical):

    background = tableColor

    val labels = Vector(
      anteLabel,
      blindLabel,
      maximumCostLabel
    )

    labels.foreach(label =>
      label.foreground = goldColor

      contents += new FlowPanel:
        opaque = false
        contents += label
    )

  contents = new BoxPanel(Orientation.Vertical):

    background = backgroundColor
    border = Swing.EmptyBorder(20, 25, 20, 25)

    contents += new FlowPanel:
      opaque = false
      contents += titleLabel

    contents += Swing.VStrut(15)
    contents += settingsPanel
    contents += previewPanel
    contents += Swing.VStrut(10)

    contents += new FlowPanel:
      opaque = false
      contents += errorLabel

    contents += new FlowPanel:
      opaque = false
      contents += startButton
      contents += exitButton

    contents += new FlowPanel:
      opaque = false

      contents += exitButton
      contents += rulesButton
      contents += rulesLanguageButton
      contents += startButton

    contents += rulesPanel

  private def readConfig(): Either[String, GameConfig] =

    balanceField.text.trim.toIntOption match

      case None =>
        Left("Enter a valid starting balance")

      case Some(balance) =>

        val selected = difficultyBox.selection.item

        if selected == "Custom" then

          customAnteField.text.trim.toIntOption match

            case None =>
              Left("Enter a valid ante")

            case Some(ante) =>
              GameConfig.create(balance, ante)

        else

          val difficulty = Difficulty.valueOf(selected)

          GameConfig.fromDifficulty(balance, difficulty)

  private def updatePreview(): Unit =

    customAnteField.enabled = difficultyBox.selection.item == "Custom"

    readConfig() match

      case Right(config) =>

        anteLabel.text = s"Ante: ${config.ante}"
        blindLabel.text = s"Blind: ${config.blind}"

        maximumCostLabel.text =
          s"Maximum round cost: ${config.maximumRoundCost}"

        errorLabel.text = " "
        startButton.enabled = true

      case Left(error) =>

        anteLabel.text = "Ante: -"
        blindLabel.text = "Blind: -"
        maximumCostLabel.text = "Maximum round cost: -"

        errorLabel.text = error
        startButton.enabled = false

  private val documentListener = new DocumentListener:

    override def insertUpdate(event: DocumentEvent): Unit =
      updatePreview()

    override def removeUpdate(event: DocumentEvent): Unit =
      updatePreview()

    override def changedUpdate(event: DocumentEvent): Unit =
      updatePreview()

  balanceField.peer.getDocument.addDocumentListener(documentListener)

  customAnteField.peer.getDocument.addDocumentListener(documentListener)

  listenTo(
    difficultyBox.selection,
    startButton,
    exitButton,
    rulesButton,
    rulesLanguageButton,
    exitButton
  )

  reactions += {

    case SelectionChanged(_) =>
      updatePreview()

    case ButtonClicked(`rulesButton`) =>

      rulesPanel.visible = !rulesPanel.visible

      rulesLanguageButton.visible = rulesPanel.visible

      if rulesPanel.visible then

        rulesButton.text = "Hide Rules"

        peer.setSize(560, 740)

      else

        rulesButton.text = "How to Play"

        peer.setSize(560, 480)

      peer.validate()
      peer.repaint()

    case ButtonClicked(`rulesLanguageButton`) =>

      rulesInGerman = !rulesInGerman

      if rulesInGerman then

        rulesText.text = GameRules.german

        rulesLanguageButton.text = "EN"

      else

        rulesText.text = GameRules.english

        rulesLanguageButton.text = "DE"

      rulesText.peer.setCaretPosition(0)

    case ButtonClicked(`startButton`) =>

      readConfig() match

        case Right(config) =>
          onStart(config)
          peer.dispose()

        case Left(error) =>
          errorLabel.text = error

    case ButtonClicked(`exitButton`) =>
      sys.exit(0)
  }

  updatePreview()
  centerOnScreen()
