package model

import data.*

import model.impl.GameModel

import fileio.FileIOInterface

trait ModelInterface:

  def getGameSnapshot: GameSnapshot

  def execute(action: GameAction): Either[String, Unit]

  def canExecute(action: GameAction): Boolean

  def undo(): Either[String, Unit]

  def redo(): Either[String, Unit]

  def nextRound(): Either[String, Unit]

  def save(): Either[String, Unit]

  def load(): Either[String, Unit]

object ModelInterface:

  def create(
      config: GameConfig = GameConfig.default,
      fileIO: FileIOInterface = FileIOInterface.json()
  ): ModelInterface =

    new GameModel(config = config, fileIO = fileIO)
