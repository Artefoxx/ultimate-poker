package data

case class SavedGame(
    playerCards: Vector[Card],
    dealerCards: Vector[Card],
    communityCards: Vector[Card],
    phase: GamePhase,
    playerBalance: Int,
    ante: Int,
    blind: Int,
    playBet: Int,
    folded: Boolean
)
