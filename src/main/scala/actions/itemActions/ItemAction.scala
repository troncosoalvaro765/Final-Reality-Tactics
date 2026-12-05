package cl.uchile.dcc
package actions.itemActions

import actions.Action
import items.Item

import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.Character

trait ItemAction extends Action {
  val item: Item
}
