package cl.uchile.dcc
package actions

import actions.itemActions.{AbstractItemAction, ItemAction}
import items.Item

import cl.uchile.dcc.controller.actionSystem.Target

class Attack(val name: String, val target: Target) extends Action {
  // For now the damage is 1 but I suppose it will be calculated
  val damage: Int = 1 
  
}
