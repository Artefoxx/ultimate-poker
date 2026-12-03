package command

import model.* 
import factory.GameFactory

case class NextRoundCommand(factory: GameFactory) extends GameCommand:
    
    override def execute(game: GameState): GameState = 

        require(
            game.phase == GamePhase.Showdown,
            "Current round is not finished"
        )

        val betting = game.betting

        val requiredBalance = betting.ante + betting.blind + betting.ante

        require(
            betting.playerBalance >= requiredBalance,
            "Not enough balance for a new round"
        )

        val newGame = factory.newGame()

        val newBetting = betting.copy(
            playerBalance = betting.playerBalance - betting.ante - betting.blind,
            playBet = 0,
            folded = false
        )

        newGame.copy(betting = newBetting)
