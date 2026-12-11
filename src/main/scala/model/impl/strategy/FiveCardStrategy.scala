package model.impl.strategy

import model.*
import model.impl.*

import model.{Card}
import model.impl.{HandValue, HandEvaluator}

private[model] object FiveCardStrategy extends HandEvaluationStrategy:
  override def evaluate(cards: Vector[Card]): HandValue =
    HandEvaluator.evaluateHand(cards)
