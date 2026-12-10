package model.strategy

import model.{Card, HandValue, HandEvaluator}

private[model] object FiveCardStrategy extends HandEvaluationStrategy:
    override def evaluate(cards: Vector[Card]): HandValue = 
        HandEvaluator.evaluateHand(cards)
