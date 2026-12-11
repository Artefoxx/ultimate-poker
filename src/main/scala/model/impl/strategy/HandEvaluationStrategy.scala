package model.impl.strategy

import model.data.*

import model.*
import model.impl.*

import model.impl.{HandValue}

private[model] trait HandEvaluationStrategy:
  def evaluate(cards: Vector[Card]): HandValue
