package model

import model.*
import model.impl.*

enum Difficulty(val percentage: Int):
  case Easy    extends Difficulty(1)
  case Normal  extends Difficulty(2)
  case Hard    extends Difficulty(5)
  case Extreme extends Difficulty(10)
