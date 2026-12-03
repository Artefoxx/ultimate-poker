package view

import scala.swing.* 
import scala.swing.event.ButtonClicked
import controller.GameController
import command.{CheckCommand, PlayCommand, FoldCommand}
import observer.Observer
import model.{Card, GamePhase}
import java.awt.Color

class GraphicalUI(controller: GameController) extends MainFrame with Observer:
    
    title = "Ultimate Poker"
    preferredSize = new Dimension(1000, 750)

    private val backgroundColor = new Color(17, 29, 23)
    private val tableColor = new Color(33, 77, 54)
    private val textColor = new Color(235, 230, 215)
    private val goldColor = new Color(200, 170, 110)

    private val checkButton = new Button("Check")
    private val statusLabel = new Label("Waiting for action")
    private val phaseLabel = new Label("Phase: PreFlop")
    private val dealerCardViews = Vector.fill(2)(new CardView)
    private val communityCardViews = Vector.fill(5)(new CardView)
    private val playerCardViews = Vector.fill(2)(new CardView)
    private val balanceLabel = new Label()
    private val anteLabel = new Label()
    private val blindLabel = new Label()
    private val playBetLabel = new Label()
    private val foldedLabel = new Label()
    private val play1Button = new Button("Play x1")
    
    private val play2Button = new Button("Play x2")
    private val play3Button = new Button("Play x3")
    private val play4Button = new Button("Play x4")

    private val foldButton = new Button("Fold")
    private val undoButton = new Button("Undo")
    private val redoButton = new Button("Redo")

    private val nextRoundButton = new Button("Next Round")

    private def createCardSection(
        sectionName: String,
        cards: Vector[CardView]
    ): BoxPanel =

        val sectionLabel = new Label(sectionName)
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

    private val bettingPanel = new FlowPanel:
        background = backgroundColor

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
            contents += Swing.HStrut(15)
        
        )

        balanceLabel.foreground = goldColor
    
    private val dealerPanel =
        createCardSection("DEALER", dealerCardViews)

    private val communityPanel =
        createCardSection("COMMUNITY CARDS", communityCardViews)

    private val playerPanel =
        createCardSection("PLAYER", playerCardViews)
    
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
            
            contents += statusPanel
            contents += actionPanel

        layout(bettingPanel) = BorderPanel.Position.North
        layout(tablePanel) = BorderPanel.Position.Center
        layout(bottomPanel) = BorderPanel.Position.South


    listenTo(
        checkButton,
        play1Button,
        play2Button,
        play3Button,
        play4Button,
        foldButton,
        undoButton,
        redoButton,
        nextRoundButton
    )

    
    reactions += {
        case ButtonClicked(`checkButton`) =>
            showResult(controller.executeCommand(CheckCommand))

        case ButtonClicked(`play1Button`) =>
            showResult(controller.executeCommand(PlayCommand(1)))

        case ButtonClicked(`play2Button`) =>
            showResult(controller.executeCommand(PlayCommand(2)))

        case ButtonClicked(`play3Button`) =>
            showResult(controller.executeCommand(PlayCommand(3)))

        case ButtonClicked(`play4Button`) =>
            showResult(controller.executeCommand(PlayCommand(4)))

        case ButtonClicked(`foldButton`) =>
            showResult(controller.executeCommand(FoldCommand))

        case ButtonClicked(`undoButton`) =>
            showResult(controller.undo())

        case ButtonClicked(`redoButton`) =>
            showResult(controller.redo())
        case ButtonClicked(`nextRoundButton`) =>
            showResult(controller.nextRound()) 
    }

    
    override def update(): Unit =
        val game = controller.getGameState

        phaseLabel.text = s"Phase: ${game.phase}"
        nextRoundButton.enabled = 
            game.phase == GamePhase.Showdown
        balanceLabel.text = s"Balance: ${game.betting.playerBalance}"
        anteLabel.text = s"Ante: ${game.betting.ante}"
        blindLabel.text = s"Blind: ${game.betting.blind}"
        playBetLabel.text = s"Play Bet: ${game.betting.playBet}"
        foldedLabel.text = s"Folded: ${game.betting.folded}"

        updateCards(playerCardViews, game.playerCards)

        val visibleCards = game.phase match
            case GamePhase.PreFlop  => 0
            case GamePhase.Flop     => 3
            case GamePhase.River    => 5
            case GamePhase.Showdown => 5

        updateCards(communityCardViews, game.communityCards.take(visibleCards))

        if game.phase == GamePhase.Showdown then
            updateCards(dealerCardViews, game.dealerCards)
        else
            dealerCardViews.foreach(cardView => cardView.showBack())
        


    controller.add(this)
    update()

    private def updateCards(
        cardViews: Vector[CardView],
        cards: Vector[Card],
    ): Unit =
        for index <- cardViews.indices do
            if (index < cards.size) then
                cardViews(index).showCard(cards(index))
            else
                cardViews(index).showEmpty()


    private def showResult(result: Either[String, Unit]): Unit =
        result match
            case Right(_) =>
                statusLabel.text = "Action completed"
            
            case Left(error) => 
                statusLabel.text = error