package cl.uchile.dcc
package testdoubles

import actions.Action
import actions.actionSystem.Target
import actions.itemActions.{EquipWeapon, UsePotion}
import actions.spells.Spell
import actions.standardActions.{Attack, Move}

import scala.collection.mutable.ArrayBuffer

// ProbeSource extends PlainSource and records which performX method each action reaches. 
// It verifies the first half of the double dispatch: an Attack calls performAttack, 
// a spell calls performSpell, and so on.

/** A source that records which perform method each action reached. */
class ProbeSource(name: String, allowed: Class[_ <: Action]*) extends PlainSource(name, allowed*) {
  val calls: ArrayBuffer[String] = ArrayBuffer()

  override def performAttack(a: Attack, t: Target): Unit = calls += "attack"
  override def performMove(m: Move, t: Target): Unit = calls += "move"
  override def performSpell(s: Spell, t: Target): Unit = calls += "spell"
  override def performPotion(p: UsePotion, t: Target): Unit = calls += "potion"
  override def performEquip(e: EquipWeapon, t: Target): Unit = calls += "equip"
}