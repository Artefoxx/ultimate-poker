import java.awt.{Component, Container, Window}
import javax.swing.*

object PokerMenuLifecycleProbe:

  private def descendants(c: Component): Vector[Component] =
    c match
      case container: Container =>
        Vector(c) ++
          container.getComponents.toVector.flatMap(descendants)
      case _ =>
        Vector(c)

  def main(args: Array[String]): Unit =

    var stage = 0

    val timer = new Timer(50, null)

    timer.setCoalesce(false)

    timer.addActionListener { _ =>
      val components = Window.getWindows.toVector
        .filter(_.isShowing)
        .flatMap(descendants)

      def click(name: String): Unit =
        components
          .collectFirst {
            case b: JButton if b.getText == name => b
          }
          .foreach { b =>
            stage += 1
            b.doClick(0)
          }

      stage match

        case 0 =>
          click("Start Game")

        case 1 =>
          click("<- Main Menu")

        case 2 =>
          components
            .collectFirst { case p: JOptionPane =>
              p
            }
            .foreach { pane =>
              stage += 1
              pane.setValue(
                Integer.valueOf(JOptionPane.YES_OPTION)
              )
            }

        case 3 =>
          components
            .collectFirst {
              case b: JButton if b.getText == "Exit Game" => b
            }
            .foreach { b =>
              stage += 1
              timer.stop()

              println("Menu lifecycle completed")

              b.doClick(0)
            }

        case _ => ()
    }

    timer.start()

    runPokerWithGui()
