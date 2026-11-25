package cl.uchile.dcc
package actions.actionSystem

import actions.Action

import cl.uchile.dcc.actions.itemActions.{EquipWeapon, UsePotion}
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.actions.standardActions.{Attack, Move}

import scala.collection.mutable
import scala.collection.mutable.Set

trait Source {
  // For now, a source can only be an entity
  val name: String
  var possibleActions: mutable.Set[Class[_ <: Action]]

  def performAttack(a: Attack, t: Target): Unit = ()
  def performMove(m: Move, t: Target): Unit = ()
  def performSpell(s: Spell, t: Target): Unit = ()
  def performPotion(p: UsePotion, t: Target): Unit = ()
  def performEquip(e: EquipWeapon, t: Target): Unit = ()

  def doAction(action: Action, target: Target): Unit =
    action.execute(this, target)
}
