package cl.uchile.dcc
package actions.itemActions

import actions.itemActions.ItemAction

import items.Item

class EquipWeapon(val name: String) extends AbstractItemAction{
  var possibleItems: Set[Item] = Set()
}
