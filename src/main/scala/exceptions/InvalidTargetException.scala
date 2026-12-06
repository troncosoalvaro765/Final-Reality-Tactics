package cl.uchile.dcc
package exceptions

import actions.Action

case class InvalidTargetException(action: Action)
  extends GameplayException(s"This target can't receive ${action.name}")
