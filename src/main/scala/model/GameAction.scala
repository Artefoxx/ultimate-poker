package model

import model.*
import model.impl.*

enum GameAction:
  case Check
  case Fold
  case Play(multiplier: Int)
