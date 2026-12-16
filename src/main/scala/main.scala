import controller.ControllerInterface
import view.TextViewInterface
import scala.annotation.tailrec
import com.google.inject.Guice
import data.GameConfig
import scala.caps.Control
@main def runPoker(): Unit =
  val injector = Guice.createInjector(new PokerModule(GameConfig.default, () => ()))

  val controller = injector.getInstance(classOf[ControllerInterface])
  val textUI = injector.getInstance(classOf[TextViewInterface])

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
