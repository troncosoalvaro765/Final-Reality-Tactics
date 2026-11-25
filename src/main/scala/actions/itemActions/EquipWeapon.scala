package cl.uchile.dcc
package actions.itemActions

import actions.itemActions.ItemAction
import items.Item

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.characters.magical.MagicalCharacter
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.Weapon

class EquipWeapon(override val name: String, val weapon: Weapon) extends AbstractItemAction(name, weapon) {
  var possibleItems: Set[Item] = Set()


  override def execute(source: Source, target: Target): Unit =
    source.performEquip(this, target)
  // Every character class has specific weapons they can and cannot equip
  // That's a lot, so I'll leave it for last
}
