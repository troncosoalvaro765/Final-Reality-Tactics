package cl.uchile.dcc
package actions.itemActions

import actions.itemActions.ItemAction
import items.Item

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.characters.{Character, MagicalCharacter}
import cl.uchile.dcc.items.weapons.Weapon

/** The action of equipping a weapon from the inventory.
 *
 * The target must be the character that equips it.
 *
 * @param name   the name of the action.
 * @param weapon the weapon to equip.
 */
class EquipWeapon(override val name: String, val weapon: Weapon) extends AbstractItemAction(name, weapon) {
  
  override def execute(source: Source, target: Target): Unit =
    source.performEquip(this, target)
}
