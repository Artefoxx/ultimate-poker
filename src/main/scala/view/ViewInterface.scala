package view

import view.impl.*

import controller.ControllerInterface
import model.GameConfig
import observer.Observer

trait ViewInterface extends Observer

trait TextViewInterface extends ViewInterface:
  def processInput(input: String): Unit

trait WindowViewInterface:
  def open(): Unit

object ViewInterface:

  def createText(
      controller: ControllerInterface
  ): TextViewInterface =
    new TextUI(controller)

  def createGraphical(
      controller: ControllerInterface,
      onBackToMenu: () => Unit = () => ()
  ): WindowViewInterface =
    new GraphicalUI(controller, onBackToMenu)

  def createMenu(
      onStart: GameConfig => Unit
  ): WindowViewInterface =
    new MainMenu(onStart)
