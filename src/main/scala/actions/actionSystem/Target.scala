package cl.uchile.dcc
package actions.actionSystem

import actions.Action

import cl.uchile.dcc.actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import cl.uchile.dcc.actions.spells.{Heal, Meteor, Purify, Spell, Thunder}
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.exceptions.InvalidTargetException


trait Target {
  // A target can be an entity, an item, or a tile
  // It must be able to do something with a received action
  // Defaults now mirror Source: whatever a target doesn't explicitly support is rejected
  def receiveAttack(a: Attack, damage: Int): Unit = throw InvalidTargetException(a)
  def receiveMove(m: Move): Unit = throw InvalidTargetException(m)
  def receivePotion(p: UsePotion): Unit = throw InvalidTargetException(p)
  def receiveEquip(e: EquipWeapon): Unit = throw InvalidTargetException(e)
  // A spell decides which of the methods below applies to it
  def receiveSpell(s: Spell): Unit = s.castOn(this)
  def receiveMeteor(m: Meteor): Unit = throw InvalidTargetException(m)
  def receiveThunder(t: Thunder): Unit = throw InvalidTargetException(t)
  def receiveHeal(h: Heal): Unit = throw InvalidTargetException(h)
  def receivePurify(p: Purify): Unit = throw InvalidTargetException(p)

  def checkCanReceiveAction(): Unit = ()
}
