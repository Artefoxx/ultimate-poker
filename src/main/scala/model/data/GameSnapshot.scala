package model.data

case class GameSnapshot(
    phase: GamePhase,
    playerBalance: Int,
    ante: Int,
    blind: Int,
    playBet: Int,
    folded: Boolean,
    playerCards: Vector[Card],
    communityCards: Vector[Card],
    dealerCards: Vector[Card],
    playerHand: Option[HandRank],
    dealerHand: Option[HandRank],
    outcome: Option[RoundOutcome],
    canStartNextRound: Boolean
)
