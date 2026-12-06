package cl.uchile.dcc
package actions.itemActions

import actions.Action
import items.Item

import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.Character

/** An action that uses an item. */
trait ItemAction extends Action {
  /** The item used by the action. */
  val item: Item
}
