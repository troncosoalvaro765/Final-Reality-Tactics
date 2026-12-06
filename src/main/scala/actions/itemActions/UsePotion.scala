package cl.uchile.dcc
package actions.itemActions

import actions.itemActions.ItemAction
import items.Item

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.items.potions.Potion
import cl.uchile.dcc.entities.characters.Character

/** The action of consuming a potion from the inventory.
 *
 * The target must be the character that drinks it.
 *
 * @param name   the name of the action.
 * @param potion the potion to consume.
 */
class UsePotion(override val name: String, val potion: Potion) extends AbstractItemAction(name,potion) {
  
  override def execute(source: Source, target: Target): Unit =
    source.performPotion(this, target)
}
