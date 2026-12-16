package model.impl.strategy

import data.*

import model.*
import model.impl.*

import model.impl.{HandValue}

private[model] trait HandEvaluationStrategy:
  def evaluate(cards: Vector[Card]): HandValue
