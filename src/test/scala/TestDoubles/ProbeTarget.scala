package cl.uchile.dcc
package TestDoubles

import actions.actionSystem.Target
import actions.itemActions.{EquipWeapon, UsePotion}
import actions.spells.{Heal, Meteor, Purify, Thunder}
import actions.standardActions.{Attack, Move}

import scala.collection.mutable.ArrayBuffer

// ProbeTarget is a Target that accepts everything and records which receiveX method it was reached by. 
// It verifies the second half of the dispatch: each spell's castOn chooses the right receive method, 
// and an attack passes the attacker's damage.

/** A target that accepts every action and records which receive method it was reached by. */
class ProbeTarget extends Target {
  val received: ArrayBuffer[String] = ArrayBuffer()

  override def receiveAttack(a: Attack, damage: Int): Unit = received += s"attack:$damage"
  override def receiveMove(m: Move): Unit = received += "move"
  override def receivePotion(p: UsePotion): Unit = received += "potion"
  override def receiveEquip(e: EquipWeapon): Unit = received += "equip"
  override def receiveMeteor(m: Meteor): Unit = received += "meteor"
  override def receiveThunder(t: Thunder): Unit = received += "thunder"
  override def receiveHeal(h: Heal): Unit = received += "heal"
  override def receivePurify(p: Purify): Unit = received += "purify"
}