package view

import scala.swing.* 
import scala.swing.event.ButtonClicked
import controller.GameController
import command.{CheckCommand, PlayCommand, FoldCommand}
import observer.Observer
import model.{Card, GamePhase}

class GraphicalUI(controller: GameController) extends MainFrame with Observer:
    
    title = "Ultimate Poker"
    preferredSize = new Dimension(900, 650)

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

    private val bettingPanel = new BoxPanel(Orientation.Horizontal):

        contents += balanceLabel
        contents += Swing.HStrut(20)
        contents += anteLabel
        contents += Swing.HStrut(20)
        contents += blindLabel
        contents += Swing.HStrut(20)
        contents += playBetLabel
        contents += Swing.HStrut(20)
        contents += foldedLabel

        maximumSize = preferredSize
    
    private val dealerPanel = new BoxPanel(Orientation.Horizontal):
        dealerCardViews.foreach(cardView => contents += cardView)
        maximumSize = preferredSize

    private val communityPanel = new BoxPanel(Orientation.Horizontal):
        communityCardViews.foreach(cardView => contents += cardView)
        maximumSize = preferredSize

    private val playerPanel = new BoxPanel(Orientation.Horizontal):
        playerCardViews.foreach(cardView => contents += cardView)
        maximumSize = preferredSize
    
    private val actionPanel = new BoxPanel(Orientation.Horizontal):
        maximumSize = new Dimension(Int.MaxValue, 40)

        contents += checkButton
        contents += play1Button
        contents += play2Button
        contents += play3Button
        contents += play4Button
        contents += foldButton
        contents += undoButton
        contents += redoButton

        maximumSize = preferredSize

    contents = new BoxPanel(Orientation.Vertical):
        contents += phaseLabel
        contents += bettingPanel

        contents += Swing.VStrut(15)

        contents += new Label("Dealer:")
        contents += dealerPanel

        contents += Swing.VStrut(15)

        contents += new Label("Community cards:")
        contents += communityPanel

        contents += Swing.VStrut(15)

        contents += new Label("Player:")
        contents += playerPanel

        contents += Swing.VStrut(30)

        contents += statusLabel
        contents += actionPanel

    listenTo(
        checkButton,
        play1Button,
        play2Button,
        play3Button,
        play4Button,
        foldButton,
        undoButton,
        redoButton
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
    }

    
    override def update(): Unit =
        val game = controller.getGameState

        phaseLabel.text = s"Phase: ${game.phase}"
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