package model.impl.validation

import model.*
import model.impl.*

private[model] object BetValidationChain:

  val validator: BetValidator =
    new StatusValidator(
      Some(
        new ActionValidator(
          Some(
            new BalanceValidator(None)
          )
        )
      )
    )
