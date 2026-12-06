package cl.uchile.dcc
package items

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.UsePotion

/** Anything a character can carry in its inventory: a weapon or a potion. */
trait Item {
  /** The name of the item. */
  val name: String

  /** The name of the item. */
  def getName: String = name
}
