package model.impl

import model.data.*

import model.*
import model.impl.*

private[model] case class BettingState(
    playerBalance: Int,
    ante: Int,
    blind: Int,
    playBet: Int,
    folded: Boolean
):
  def canStartNextRound: Boolean =
    playerBalance.toLong >= ante.toLong * 2 + blind

private[model] object BettingState:

  def initial: BettingState =
    initial(GameConfig.default)

  def initial(config: GameConfig): BettingState =
    BettingState(
      playerBalance = config.startingBalance - config.ante - config.blind,
      ante = config.ante,
      blind = config.blind,
      playBet = 0,
      folded = false
    )
