package view.impl

import data.*

import view.*

import scala.swing.*
import scala.swing.event.ButtonClicked
import controller.ControllerInterface
import observer.Observer
import java.awt.Color
import javax.swing.border.Border
private[view] class GraphicalUI(
    controller: ControllerInterface,
    onBackToMenu: () => Unit = () => ()
) extends MainFrame
    with ViewInterface
    with WindowViewInterface:

  title = "Ultimate Poker"
  preferredSize = new Dimension(1000, 750)

  private val backgroundColor = new Color(17, 29, 23)
  private val tableColor      = new Color(33, 77, 54)
  private val textColor       = new Color(235, 230, 215)
  private val goldColor       = new Color(200, 170, 110)

  private val dealerHandLabel  = new Label("DEALER")
  private val playerHandLabel  = new Label("PLAYER")
  private val roundResultLabel = new Label("")

  roundResultLabel.foreground = goldColor
  roundResultLabel.font = new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22)

  private val checkButton        = new Button("Check")
  private val statusLabel        = new Label("Waiting for action")
  private val phaseLabel         = new Label("Phase: PreFlop")
  private val dealerCardViews    = Vector.fill(2)(new CardView)
  private val communityCardViews = Vector.fill(5)(new CardView)
  private val playerCardViews    = Vector.fill(2)(new CardView)
  private val balanceLabel       = new Label()
  private val anteLabel          = new Label()
  private val blindLabel         = new Label()
  private val playBetLabel       = new Label()
  private val foldedLabel        = new Label()
  private val play1Button        = new Button("Play x1")

  private val play2Button = new Button("Play x2")
  private val play3Button = new Button("Play x3")
  private val play4Button = new Button("Play x4")

  private val foldButton = new Button("Fold")

  private val undoButton = new Button("Undo")
  private val redoButton = new Button("Redo")

  private val saveButton = new Button("Save")
  private val loadButton = new Button("Load")

  private val nextRoundButton = new Button("Next Round")

  private val menuButton = new Button("<- Main Menu")

  private def createCardSection(
      sectionLabel: Label,
      cards: Vector[CardView]
  ): BoxPanel =

    sectionLabel.foreground = textColor

    val titlePanel = new FlowPanel:
      opaque = false
      contents += sectionLabel
      maximumSize = new Dimension(Int.MaxValue, 30)

    val cardsPanel = new FlowPanel:
      opaque = false

      cards.foreach(cardView => contents += cardView)

      maximumSize = new Dimension(Int.MaxValue, 125)

    new BoxPanel(Orientation.Vertical):
      opaque = false

      contents += Swing.VGlue
      contents += titlePanel
      contents += cardsPanel
      contents += Swing.VGlue

  private val bettingPanel = new GridPanel(1, 6):
    background = backgroundColor
    hGap = 10

    val labels = Vector(
      balanceLabel,
      anteLabel,
      blindLabel,
      playBetLabel,
      foldedLabel,
      phaseLabel
    )

    labels.foreach(label =>
      label.foreground = textColor

      contents += label
    )

    balanceLabel.foreground = goldColor

  private val topPanel = new BorderPanel:
    background = backgroundColor

    layout(menuButton) = BorderPanel.Position.West
    layout(bettingPanel) = BorderPanel.Position.Center

  private val dealerPanel =
    createCardSection(dealerHandLabel, dealerCardViews)

  private val communityPanel =
    createCardSection(new Label("COMMUNITY CARDS"), communityCardViews)

  private val playerPanel =
    createCardSection(playerHandLabel, playerCardViews)

  private val actionPanel = new FlowPanel:

    background = backgroundColor

    contents += checkButton
    contents += play1Button
    contents += play2Button
    contents += play3Button
    contents += play4Button
    contents += foldButton
    contents += undoButton
    contents += redoButton
    contents += nextRoundButton
    contents += saveButton
    contents += loadButton

  private val tablePanel = new GridPanel(3, 1):

    background = tableColor
    border = Swing.LineBorder(goldColor, 4)

    contents += dealerPanel
    contents += communityPanel
    contents += playerPanel

  contents = new BorderPanel:

    background = backgroundColor
    border = Swing.EmptyBorder(15, 15, 15, 15)

    statusLabel.foreground = textColor

    val bottomPanel = new BoxPanel(Orientation.Vertical):
      background = backgroundColor

      val statusPanel = new FlowPanel:
        opaque = false
        contents += statusLabel

      contents += new FlowPanel:
        opaque = false
        contents += roundResultLabel

      contents += statusPanel
      contents += actionPanel

    layout(tablePanel) = BorderPanel.Position.Center
    layout(bottomPanel) = BorderPanel.Position.South
    layout(topPanel) = BorderPanel.Position.North

  listenTo(
    checkButton,
    play1Button,
    play2Button,
    play3Button,
    play4Button,
    foldButton,
    undoButton,
    redoButton,
    nextRoundButton,
    menuButton,
    saveButton,
    loadButton
  )

  reactions += {
    case ButtonClicked(`checkButton`) =>
      showResult(controller.check())

    case ButtonClicked(`play1Button`) =>
      showResult(controller.play(1))

    case ButtonClicked(`play2Button`) =>
      showResult(controller.play(2))

    case ButtonClicked(`play3Button`) =>
      showResult(controller.play(3))

    case ButtonClicked(`play4Button`) =>
      showResult(controller.play(4))

    case ButtonClicked(`foldButton`) =>
      showResult(controller.fold())

    case ButtonClicked(`undoButton`) =>
      showResult(controller.undo())

    case ButtonClicked(`redoButton`) =>
      showResult(controller.redo())

    case ButtonClicked(`nextRoundButton`) =>
      showResult(controller.nextRound())

    case ButtonClicked(`saveButton`) =>
      showResult(controller.save())

    case ButtonClicked(`loadButton`) =>
      showResult(controller.load())

    case ButtonClicked(`menuButton`) =>

      val answer = Dialog.showConfirmation(
        parent = this,
        message = "Your current game will be lost. Return to main menu?",
        title = "Return to Main Menu",
        optionType = Dialog.Options.YesNo
      )

      if answer == Dialog.Result.Yes then
        controller.remove(this)
        onBackToMenu()
        peer.dispose()
  }

  override def update(): Unit =

    roundResultLabel.foreground = goldColor

    val game = controller.getGameSnapshot

    checkButton.enabled = controller.canCheck
    foldButton.enabled = controller.canFold

    play1Button.enabled = controller.canPlay(1)
    play2Button.enabled = controller.canPlay(2)
    play3Button.enabled = controller.canPlay(3)
    play4Button.enabled = controller.canPlay(4)

    phaseLabel.text = s"Phase: ${game.phase}"

    nextRoundButton.enabled = game.canStartNextRound

    balanceLabel.text = s"Balance: ${game.playerBalance}"
    anteLabel.text = s"Ante: ${game.ante}"
    blindLabel.text = s"Blind: ${game.blind}"
    playBetLabel.text = s"Play Bet: ${game.playBet}"
    foldedLabel.text = s"Folded: ${game.folded}"

    updateCards(playerCardViews, game.playerCards)
    updateCards(communityCardViews, game.communityCards)

    playerHandLabel.text = game.playerHand match
      case Some(rank) => s"PLAYER: $rank"
      case None       => "PLAYER"

    dealerHandLabel.text = game.dealerHand match
      case Some(rank) => s"DEALER: $rank"
      case None       => "DEALER"

    if game.phase == GamePhase.Showdown then

      updateCards(dealerCardViews, game.dealerCards)

      roundResultLabel.text = game.outcome match
        case Some(RoundOutcome.PlayerWin) => "PLAYER WINS"
        case Some(RoundOutcome.DealerWin) => "DEALER WINS"
        case Some(RoundOutcome.Tie)       => "TIE"
        case Some(RoundOutcome.Folded)    => "PLAYER FOLDED"
        case None                         => ""

      if !game.canStartNextRound then

        roundResultLabel.text = roundResultLabel.text + " -- GAME OVER"

        roundResultLabel.foreground = new Color(255, 100, 100)

    else

      dealerCardViews.foreach(cardView => cardView.showBack())

      roundResultLabel.text = ""

  controller.add(this)
  update()

  private def updateCards(
      cardViews: Vector[CardView],
      cards: Vector[Card]
  ): Unit =
    for index <- cardViews.indices do
      if index < cards.size then cardViews(index).showCard(cards(index))
      else cardViews(index).showEmpty()

  private def showResult(result: Either[String, Unit]): Unit =
    result match
      case Right(_) =>
        statusLabel.text = "Action completed"

      case Left(error) =>
        statusLabel.text = error
