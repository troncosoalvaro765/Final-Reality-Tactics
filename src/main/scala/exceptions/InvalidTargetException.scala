package cl.uchile.dcc
package exceptions

import actions.Action

/** An action was aimed at a target that doesn't support it, or that breaks a team rule, such as
 * attacking an ally.
 *
 * @param action the rejected action.
 */
case class InvalidTargetException(action: Action)
  extends GameplayException(s"This target can't receive ${action.name}")
