package model

import model.*
import model.impl.*

import model.impl.GameModel

trait ModelInterface:

  def getGameSnapshot: GameSnapshot

  def execute(action: GameAction): Either[String, Unit]

  def canExecute(action: GameAction): Boolean

  def undo(): Either[String, Unit]

  def redo(): Either[String, Unit]

  def nextRound(): Either[String, Unit]

object ModelInterface:

  def create(
      config: GameConfig = GameConfig.default
  ): ModelInterface =

    new GameModel(config = config)
