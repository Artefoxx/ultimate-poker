import controller.ControllerInterface
import model.{GameConfig, ModelInterface}
import view.{MainMenu, TextUI, GraphicalUI}
import scala.io.StdIn
import scala.annotation.tailrec
import javax.swing.SwingUtilities

@main def runPokerWithGui(): Unit =

  var activeTextUI: Option[TextUI] = None

  def openMenu(): Unit =

    val menu = new MainMenu(config =>
      openGame(config)
    )

    menu.open()

  def openGame(config: GameConfig): Unit =

    val model = ModelInterface.create(config) 
    
    val controller = ControllerInterface.create(model)

    val textUI = new TextUI(controller)

    activeTextUI = Some(textUI)

    controller.add(textUI)
    textUI.update()

    val graphicalUI = new GraphicalUI(
      controller,
      () =>
        controller.remove(textUI)
        activeTextUI = None
        openMenu()
    )

    graphicalUI.open()

  SwingUtilities.invokeAndWait(() => openMenu())

  @tailrec
  def gameLoop(): Unit =

    println(
      "Enter a command (check / play 1-4 / fold / undo / redo / next / quit):"
    )

    Option(StdIn.readLine()) match

      case Some(input) if input.trim.toLowerCase == "quit" =>
        sys.exit(0)

      case Some(input) =>

        SwingUtilities.invokeAndWait { () =>

          activeTextUI match

            case Some(textUI) =>
              textUI.processInput(input)

            case None =>
              println("Start a game in the main menu first.")
        }

        gameLoop()

      case None => ()

  gameLoop()