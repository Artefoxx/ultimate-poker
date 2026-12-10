package model

private[model] case class HandValue(
    rank: HandRank,
    kickers: Vector[Int]
)
