package model

final class GameConfig private (
    val startingBalance: Int,
    val ante: Int
):
    def blind: Int = ante

    def maximumRoundCost: Int = ante * 6

object GameConfig:
    
    val default: GameConfig =
        new GameConfig(1000, 10)

    def create(
        startingBalance: Int,
        ante: Int
    ): Either[String, GameConfig] =

        if startingBalance <= 0 then
            Left("Starting balance must be positive")
        
        else if ante <= 0 then
            Left("Ante must be positive")

        else if startingBalance < ante.toLong * 6 then 
            Left("Starting balance is too low for this ante")
        
        else 
            Right(new GameConfig(startingBalance, ante))

    
    def fromDifficulty(
        startingBalance: Int,
        difficulty: Difficulty
    ): Either[String, GameConfig] =

        val calculatedAnte = 
            (startingBalance.toLong * difficulty.percentage / 100).toInt
        
        val ante = math.max(1, calculatedAnte)

        create(startingBalance, ante)
