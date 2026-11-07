package cl.uchile.dcc
package actions.actionSystem

import actions.Action

import cl.uchile.dcc.actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.actions.standardActions.{Attack, Move}


trait Target {
  // A target can be an entity, an item, or a tile
  // It must be able to do something with a received action
  def receiveAttack(a: Attack, damage: Int): Unit = ()
  def receiveMove(m: Move): Unit = ()
  def receiveSpell(s: Spell): Unit = ()
  def receivePotion(p: UsePotion): Unit = ()
  def receiveEquip(e: EquipWeapon): Unit = ()

  def checkCanReceiveAction(): Unit = ()
}
