package cl.uchile.dcc
package actions

import actions.itemActions.ItemAction

class EquipWeapon extends ItemAction{
  var possibleItems: Set[String] = Set("Weapon")
}
