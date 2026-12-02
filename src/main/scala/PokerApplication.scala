
import controller.GameController
import view.{TextUI, GraphicalUI}
import scala.io.StdIn
import javax.swing.SwingUtilities

@main def runPokerWithGui(): Unit =

  val controller = new GameController()
  val textUI = new TextUI(controller)

  SwingUtilities.invokeAndWait(() => {
    controller.add(textUI)
    textUI.update()

    val graphicalUI = new GraphicalUI(controller)
    graphicalUI.open()
  })

  def gameLoop(): Unit =
    val input = StdIn.readLine()

    if input != null && input.trim.toLowerCase != "quit" then

      SwingUtilities.invokeAndWait(() => {
        textUI.processInput(input)
      })

      gameLoop()

  gameLoop()
  sys.exit(0)
