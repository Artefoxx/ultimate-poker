import controller.ControllerInterface
import view.ViewInterface
import scala.annotation.tailrec
import model.ModelInterface

@main def runPoker(): Unit =
  val model = ModelInterface.create()

  val controller = ControllerInterface.create(model)
  val textUI     = ViewInterface.createText(controller)

  controller.add(textUI)
  textUI.update()

  @tailrec
  def gameLoop(): Unit =
    println(
      "Enter a command (check / play 1-4 / fold / undo / redo / next / quit):"
    )

    val input = Option(scala.io.StdIn.readLine())
      .map(_.trim.toLowerCase)

    input match
      case Some("quit") | None =>
        println("Thanks for playing Ultimate Poker!")

      case Some(value) =>
        textUI.processInput(value)
        gameLoop()

  gameLoop()
