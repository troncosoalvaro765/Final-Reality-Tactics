package cl.uchile.dcc
package actions

import actions.itemActions.ItemAction

class UsePotion extends ItemAction{
  var possibleItems: Set[String] = Set("Potion")
}
