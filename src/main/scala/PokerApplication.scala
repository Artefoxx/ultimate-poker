import model.data.*
import controller.ControllerInterface
import model.{ModelInterface}
import view.{ViewInterface, TextViewInterface}
import scala.io.StdIn
import scala.annotation.tailrec
import javax.swing.SwingUtilities

@main def runPokerWithGui(args: String*): Unit =

  var activeTextUI: Option[TextViewInterface] = None

  def openMenu(): Unit =

    val menu = ViewInterface.createMenu(config => openGame(config))

    menu.open()

  def openGame(config: GameConfig): Unit =

    val model = ModelInterface.create(config)

    val controller = ControllerInterface.create(model)

    val textUI = ViewInterface.createText(controller)

    activeTextUI = Some(textUI)

    controller.add(textUI)
    textUI.update()

    val graphicalUI = ViewInterface.createGraphical(
      controller,
      () =>
        controller.remove(textUI)
        activeTextUI = None
        openMenu()
    )

    graphicalUI.open()

  SwingUtilities.invokeAndWait { () =>
    if args.contains("--quick-start") then openGame(GameConfig.default)
    else openMenu()
  }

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

      case None => sys.exit(0)

  gameLoop()
