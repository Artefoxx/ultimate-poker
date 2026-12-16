package view

import view.impl.*

import java.awt.{Component, Container}
import javax.swing.*

private[view] object SwingTestUtils:

  def descendants(c: Component): Vector[Component] =
    c match
      case container: Container =>
        Vector(c) ++
          container.getComponents.toVector.flatMap(descendants)

      case _ =>
        Vector(c)

  def labels(c: Component): Vector[String] =
    descendants(c).collect { case label: JLabel =>
      label.getText
    }

  def button(c: Component, name: String): JButton =
    descendants(c).collectFirst {
      case b: JButton if b.getText == name => b
    }.get
