package view.impl

import model.data.*

private[view] object GameRules:

  val english: String =
    """ULTIMATE POKER - RULES
      |
      |1. OBJECTIVE
      |
      |Ultimate Poker is played against the dealer.
      |Both the player and the dealer receive two cards.
      |Five community cards are placed on the table.
      |
      |The objective is to create the best possible
      |five-card poker hand using the seven available cards.
      |
      |2. BETTING
      |
      |At the beginning of each round, two mandatory
      |bets are placed automatically:
      |
      |- Ante
      |- Blind
      |
      |Ante and Blind are always equal and remain
      |fixed throughout the entire game.
      |
      |The additional Play bet depends on the game phase.
      |
      |3. GAME PHASES
      |
      |PRE-FLOP
      |You receive your two private cards.
      |Available actions:
      |- Check
      |- Play x3
      |- Play x4
      |
      |FLOP
      |Three community cards are revealed.
      |If you have not placed a Play bet:
      |- Check
      |- Play x2
      |
      |RIVER
      |The remaining two community cards are revealed.
      |If you have not placed a Play bet:
      |- Play x1
      |- Fold
      |
      |SHOWDOWN
      |The dealer's cards are revealed.
      |Both poker hands are compared and bets are settled.
      |
      |A Play bet can only be placed once per round.
      |
      |4. DEALER QUALIFICATION
      |
      |The dealer qualifies with at least one pair.
      |
      |If the dealer does not qualify, the Ante is
      |returned instead of being won or lost.
      |
      |5. PAYOUTS
      |
      |PLAYER WINS:
      |- Ante pays 1:1 if the dealer qualifies.
      |- Play pays 1:1.
      |- Blind pays according to the winning hand.
      |
      |DEALER WINS:
      |- Play and Blind are lost.
      |- Ante is lost if the dealer qualifies.
      |- Otherwise, Ante is returned.
      |
      |TIE:
      |- All three bets are returned.
      |
      |FOLD:
      |- All placed bets are lost.
      |
      |6. BLIND PAYOUT TABLE
      |
      |Royal Flush:       500:1
      |Straight Flush:     50:1
      |Four of a Kind:     10:1
      |Full House:          3:1
      |Flush:               3:2
      |Straight:            1:1
      |Other winning hands: Push
      |
      |The ratios represent net profit.
      |The original Blind stake is returned additionally.
      |Push means that only the original stake is returned.
      |Fractional chips are rounded down.
      |
      |7. POKER HAND RANKINGS
      |
      |From strongest to weakest:
      |
      |1. Royal Flush
      |2. Straight Flush
      |3. Four of a Kind
      |4. Full House
      |5. Flush
      |6. Straight
      |7. Three of a Kind
      |8. Two Pair
      |9. One Pair
      |10. High Card
      |
      |8. GAME SETTINGS
      |
      |Easy:     Ante = 1% of starting balance
      |Normal:   Ante = 2% of starting balance
      |Hard:     Ante = 5% of starting balance
      |Extreme:  Ante = 10% of starting balance
      |Custom:   Choose your own Ante
      |
      |The maximum possible loss per round is 6x Ante.
      |
      |9. GAME OVER
      |
      |A new round requires at least 3x Ante:
      |Ante + Blind + minimum Play bet.
      |
      |If your balance is insufficient, the game ends.
      |You can return to the main menu and start a new game.
      |
      |10. UNDO AND REDO
      |
      |Undo restores a previous game state.
      |Redo restores an undone game state.
      |""".stripMargin

  val german: String =
    """ULTIMATE POKER - SPIELREGELN
      |
      |1. SPIELZIEL
      |
      |Ultimate Poker wird gegen den Dealer gespielt.
      |Der Spieler und der Dealer erhalten jeweils zwei Karten.
      |Fünf Gemeinschaftskarten werden auf dem Tisch ausgelegt.
      |
      |Ziel ist es, aus den sieben verfügbaren Karten
      |die bestmögliche Pokerhand aus fünf Karten zu bilden.
      |
      |2. EINSÄTZE
      |
      |Zu Beginn jeder Runde werden automatisch
      |zwei Pflichteinsätze gesetzt:
      |
      |- Ante
      |- Blind
      |
      |Ante und Blind sind immer gleich hoch und bleiben
      |während des gesamten Spiels unverändert.
      |
      |Der zusätzliche Play-Einsatz hängt von der Spielphase ab.
      |
      |3. SPIELPHASEN
      |
      |PRE-FLOP
      |Du erhältst deine zwei eigenen Karten.
      |Mögliche Aktionen:
      |- Check (Abwarten)
      |- Play x3
      |- Play x4
      |
      |FLOP
      |Drei Gemeinschaftskarten werden aufgedeckt.
      |Falls noch kein Play-Einsatz gesetzt wurde:
      |- Check
      |- Play x2
      |
      |RIVER
      |Die letzten zwei Gemeinschaftskarten werden aufgedeckt.
      |Falls noch kein Play-Einsatz gesetzt wurde:
      |- Play x1
      |- Fold (Aufgeben)
      |
      |SHOWDOWN
      |Die Karten des Dealers werden aufgedeckt.
      |Die Pokerhände werden verglichen und die Einsätze
      |entsprechend dem Ergebnis abgerechnet.
      |
      |Der Play-Einsatz darf pro Runde nur einmal gesetzt werden.
      |
      |4. QUALIFIKATION DES DEALERS
      |
      |Der Dealer qualifiziert sich mit mindestens einem Paar.
      |
      |Qualifiziert sich der Dealer nicht, wird der Ante-Einsatz
      |zurückerstattet, statt gewonnen oder verloren zu werden.
      |
      |5. AUSZAHLUNGEN
      |
      |SPIELER GEWINNT:
      |- Ante zahlt 1:1, wenn sich der Dealer qualifiziert.
      |- Play zahlt 1:1.
      |- Blind zahlt abhängig von der Gewinnerhand.
      |
      |DEALER GEWINNT:
      |- Play und Blind gehen verloren.
      |- Ante geht verloren, wenn sich der Dealer qualifiziert.
      |- Andernfalls wird Ante zurückerstattet.
      |
      |UNENTSCHIEDEN:
      |- Alle drei Einsätze werden zurückerstattet.
      |
      |FOLD:
      |- Alle gesetzten Einsätze gehen verloren.
      |
      |6. BLIND-AUSZAHLUNGSTABELLE
      |
      |Royal Flush:          500:1
      |Straight Flush:        50:1
      |Vierling:              10:1
      |Full House:             3:1
      |Flush:                  3:2
      |Straße:                 1:1
      |Andere Gewinnerhände:   Push
      |
      |Die Verhältnisse geben den Reingewinn an.
      |Der ursprüngliche Blind-Einsatz wird zusätzlich
      |zurückerstattet.
      |
      |Push bedeutet, dass nur der ursprüngliche Einsatz
      |zurückerstattet wird.
      |Nicht ganzzahlige Chipgewinne werden abgerundet.
      |
      |7. RANGFOLGE DER POKERHÄNDE
      |
      |Von der stärksten zur schwächsten Hand:
      |
      |1. Royal Flush
      |2. Straight Flush
      |3. Vierling
      |4. Full House
      |5. Flush
      |6. Straße
      |7. Drilling
      |8. Zwei Paare
      |9. Ein Paar
      |10. Höchste Karte
      |
      |8. SPIELEINSTELLUNGEN
      |
      |Easy:     Ante = 1% des Startguthabens
      |Normal:   Ante = 2% des Startguthabens
      |Hard:     Ante = 5% des Startguthabens
      |Extreme:  Ante = 10% des Startguthabens
      |Custom:   Individueller Ante-Einsatz
      |
      |Der berechnete Ante beträgt mindestens einen Chip.
      |Der maximale Verlust pro Runde beträgt 6x Ante.
      |
      |9. SPIELENDE
      |
      |Für eine neue Runde wird mindestens der dreifache
      |Ante-Einsatz benötigt:
      |Ante + Blind + minimaler Play-Einsatz.
      |
      |Reicht das Guthaben nicht aus, endet das Spiel.
      |Über das Hauptmenü kann ein neues Spiel gestartet werden.
      |
      |10. UNDO UND REDO
      |
      |Undo stellt einen vorherigen Spielzustand wieder her.
      |Redo stellt einen rückgängig gemachten Spielzustand
      |wieder her.
      |""".stripMargin
