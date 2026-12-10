package model.strategy

import model.{Card, HandValue}

private[model] trait HandEvaluationStrategy:
    def evaluate(cards: Vector[Card]): HandValue