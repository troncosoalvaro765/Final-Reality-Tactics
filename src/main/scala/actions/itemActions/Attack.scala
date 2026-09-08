package cl.uchile.dcc
package actions

import items.Item

import cl.uchile.dcc.actions.itemActions.ItemAction

class Attack extends ItemAction {
  var possibleItems: Set[String] = Set("Weapons")
}
