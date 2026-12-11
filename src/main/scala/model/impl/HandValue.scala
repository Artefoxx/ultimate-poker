package model.impl

import model.*
import model.impl.*

private[model] case class HandValue(
    rank: HandRank,
    kickers: Vector[Int]
)
