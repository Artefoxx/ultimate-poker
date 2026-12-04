import controller.GameController
import view.{TextUI, GraphicalUI}
import scala.io.StdIn
import javax.swing.SwingUtilities

@main def runPokerWithGui(): Unit =

  val controller = new GameController()
  val textUI     = new TextUI(controller)

  SwingUtilities.invokeAndWait { () =>
    controller.add(textUI)
    textUI.update()

    val graphicalUI = new GraphicalUI(controller)
    graphicalUI.open()
  }

  def gameLoop(): Unit =
    println(
      "Enter a command (check / play 1-4 / fold / undo / redo / next / quit):"
    )

    Option(StdIn.readLine()) match
      case Some(input) if input.trim.toLowerCase != "quit" =>
        SwingUtilities.invokeAndWait(() => textUI.processInput(input))

        gameLoop()

      case _ => ()

  gameLoop()
  sys.exit(0)
