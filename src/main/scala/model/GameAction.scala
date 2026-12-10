package model

enum GameAction:
    case Check
    case Fold
    case Play(multiplier: Int)
