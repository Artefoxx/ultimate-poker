import data.*
import controller.ControllerInterface
import view.{ViewInterface, TextViewInterface}
import scala.io.StdIn
import scala.annotation.tailrec
import javax.swing.SwingUtilities
import com.google.inject.Guice
import view.WindowViewInterface
import scala.caps.Control
import fileio.FileIOInterface

@main def runPokerWithGui(args: String*): Unit =

  val fileIO =
    if args.contains("--xml") then FileIOInterface.xml()
    else FileIOInterface.json()

  var activeTextUI: Option[TextViewInterface] = None

  def openMenu(): Unit =

    val menu = ViewInterface.createMenu(config => openGame(config))

    menu.open()

  def openGame(config: GameConfig): Unit =

    val module = new PokerModule(
      config,
      () =>
        activeTextUI = None
        openMenu()
      ,
      fileIO
    )

    val injector = Guice.createInjector(module)

    val controller  = injector.getInstance(classOf[ControllerInterface])
    val textUI      = injector.getInstance(classOf[TextViewInterface])
    val graphicalUI = injector.getInstance(classOf[WindowViewInterface])

    activeTextUI = Some(textUI)

    controller.add(textUI)
    textUI.update()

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
