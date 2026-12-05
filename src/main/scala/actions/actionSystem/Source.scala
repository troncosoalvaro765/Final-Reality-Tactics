package cl.uchile.dcc
package actions.actionSystem

import actions.Action

import cl.uchile.dcc.actions.itemActions.{EquipWeapon, UsePotion}
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.exceptions.InvalidActionException

import scala.collection.mutable
import scala.collection.mutable.Set

trait Source {
  // For now, a source can only be an entity
  val name: String
  var possibleActions: mutable.Set[Class[_ <: Action]]

  def performAttack(a: Attack, t: Target): Unit = throw new InvalidActionException(this)
  def performMove(m: Move, t: Target): Unit = throw new InvalidActionException(this)
  def performSpell(s: Spell, t: Target): Unit = throw new InvalidActionException(this)
  def performPotion(p: UsePotion, t: Target): Unit = throw new InvalidActionException(this)
  def performEquip(e: EquipWeapon, t: Target): Unit = throw new InvalidActionException(this)

  def execute(action: Action, target: Target): Unit = {
    if (!possibleActions.exists(_.isAssignableFrom(action.getClass)))
      throw new InvalidActionException(this)
    action.execute(this, target)
  }
}
