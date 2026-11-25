package cl.uchile.dcc
package actions.standardActions

import actions.Action
import actions.itemActions.{AbstractItemAction, ItemAction}
import items.Item

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity

class Attack(val name: String, val target: Target) extends Action {
  // For now the damage is 1, but I suppose it will be calculated
  val damage: Int = 1 
  
  override def execute(source: Source, target: Target): Unit =
    source.performAttack(this, target)
}
