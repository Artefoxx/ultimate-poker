package controller

import data.*

import controller.impl.GameController

import observer.Observer
import model.ModelInterface

trait ControllerInterface:

  def getGameSnapshot: GameSnapshot

  def check(): Either[String, Unit]
  def play(multiplier: Int): Either[String, Unit]
  def fold(): Either[String, Unit]

  def canCheck: Boolean
  def canPlay(multiplier: Int): Boolean
  def canFold: Boolean

  def executeInput(input: String): Either[String, Unit]

  def undo(): Either[String, Unit]

  def redo(): Either[String, Unit]

  def nextRound(): Either[String, Unit]

  def add(observer: Observer): Unit

  def remove(observer: Observer): Unit

  def save(): Either[String, Unit]

  def load(): Either[String, Unit]

object ControllerInterface:

  def create(model: ModelInterface): ControllerInterface =
    new GameController(model)
