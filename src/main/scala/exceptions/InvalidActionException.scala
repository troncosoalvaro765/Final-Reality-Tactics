package cl.uchile.dcc
package exceptions

import actions.actionSystem.Source

/** A source tried to execute an action it doesn't support, or one that belongs to someone else.
 *
 * @param source the source that can't execute the action.
 */
case class InvalidActionException(source: Source)
  extends GameplayException(s"${source.name} can´t execute this action!")