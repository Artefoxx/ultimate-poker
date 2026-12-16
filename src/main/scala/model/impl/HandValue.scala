package model.impl

import data.*

import model.*
import model.impl.*

private[model] case class HandValue(
    rank: HandRank,
    kickers: Vector[Int]
)
