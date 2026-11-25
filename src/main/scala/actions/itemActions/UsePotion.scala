package cl.uchile.dcc
package actions.itemActions

import actions.itemActions.ItemAction
import items.Item

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.items.potions.Potion
import cl.uchile.dcc.entities.characters.Character

class UsePotion(override val name: String, val potion: Potion) extends AbstractItemAction(name,potion) {
  var possibleItems: Set[Item] = Set()
  
  override def execute(source: Source, target: Target): Unit =
    source.performPotion(this, target)
}
