package model

import model.data.*

import model.*
import model.impl.*

object RoundTestData:

  def cards(s: String): Vector[Card] =
    s.split(" ").toVector.map { c =>
      Card(
        Rank.values("23456789TJQKA".indexOf(c(0))),
        c(1) match
          case 'h' => Suit.Hearts
          case 'd' => Suit.Diamond
          case 's' => Suit.Spades
          case 'c' => Suit.Clubs
      )
    }

  def game(
      player: String,
      dealer: String,
      board: String
  ): GameState =
    GameState(
      cards(player),
      cards(dealer),
      cards(board),
      GamePhase.Showdown,
      BettingState(940, 10, 10, 40, false)
    )

  val winningGame =
    game("Ks Jd", "9h 7c", "2s 5h 9d Jc Kh")

  val losingGame = winningGame.copy(
    playerCards = winningGame.dealerCards,
    dealerCards = winningGame.playerCards
  )

  val tieGame =
    game("2d 3h", "4c 5d", "Ts Js Qs Ks As")
