package cl.uchile.dcc
package actions.actionSystem

import actions.Action

import cl.uchile.dcc.actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import cl.uchile.dcc.actions.spells.{Heal, Meteor, Purify, Spell, Thunder}
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.exceptions.InvalidTargetException

/** Something that can receive actions: an entity or a tile.
 *
 * For every kind of action there is a "receive" method that rejects the action by default, so a
 * target only has to override the ones it supports.
 */
trait Target {

  /** Receives an attack.
   *
   * @param a      the attack.
   * @param damage the attack points of the attacker.
   * @throws exceptions.InvalidTargetException if this target can't be attacked.
   */
  def receiveAttack(a: Attack, damage: Int): Unit = throw InvalidTargetException(a)

  /** Receives a move.
   *
   * @throws exceptions.InvalidTargetException if this target can't be moved onto.
   */
  def receiveMove(m: Move): Unit = throw InvalidTargetException(m)

  /** Receives a potion.
   *
   * @throws exceptions.InvalidTargetException if this target can't consume potions.
   */
  def receivePotion(p: UsePotion): Unit = throw InvalidTargetException(p)

  /** Receives a weapon to equip.
   *
   * @throws exceptions.InvalidTargetException if this target can't equip weapons.
   */
  def receiveEquip(e: EquipWeapon): Unit = throw InvalidTargetException(e)

  /** Receives a spell, letting the spell choose which of the methods below applies to it. */
  def receiveSpell(s: Spell): Unit = s.castOn(this)

  /** Receives a Meteor.
   *
   * @throws exceptions.InvalidTargetException if this target can't be hit by a Meteor.
   */
  def receiveMeteor(m: Meteor): Unit = throw InvalidTargetException(m)

  /** Receives a Thunder.
   *
   * @throws exceptions.InvalidTargetException if this target can't be hit by a Thunder.
   */
  def receiveThunder(t: Thunder): Unit = throw InvalidTargetException(t)

  /** Receives a Heal.
   *
   * @throws exceptions.InvalidTargetException if this target can't be healed.
   */
  def receiveHeal(h: Heal): Unit = throw InvalidTargetException(h)

  /** Receives a Purify.
   *
   * @throws exceptions.InvalidTargetException if this target can't be purified.
   */
  def receivePurify(p: Purify): Unit = throw InvalidTargetException(p)

  /** Checks that this target is in a state to receive any action. Does nothing by default.
   *
   * @throws exceptions.DefeatedEntityException for a defeated entity.
   */
  def checkCanReceiveAction(): Unit = ()
}
