package cl.uchile.dcc
package actions.actionSystem

import actions.Action

import cl.uchile.dcc.actions.itemActions.{EquipWeapon, UsePotion}
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.exceptions.InvalidActionException

import scala.collection.mutable
import scala.collection.mutable.Set

/** Something that can execute actions, such as an entity.
 *
 * A source declares which kinds of action it supports in [[getPossibleActions]]. For every kind
 * of action there is a `perform` method that rejects the action by default, so a source only
 * has to override the ones it supports.
 */
trait Source {
  /** The name of the source. */
  val name: String

  /** The classes of action this source is allowed to execute. */
  def getPossibleActions: Set[Class[_ <: Action]]

  /** Performs an attack on the target.
   *
   * @throws exceptions.InvalidActionException if the source can't attack.
   */
  def performAttack(a: Attack, t: Target): Unit = throw new InvalidActionException(this)

  /** Performs a move.
   *
   * @throws exceptions.InvalidActionException if the source can't move.
   */
  def performMove(m: Move, t: Target): Unit = throw new InvalidActionException(this)

  /** Casts a spell on the target.
   *
   * @throws exceptions.InvalidActionException if the source can't cast spells.
   */
  def performSpell(s: Spell, t: Target): Unit = throw new InvalidActionException(this)

  /** Consumes a potion.
   *
   * @throws exceptions.InvalidActionException if the source can't use potions.
   */
  def performPotion(p: UsePotion, t: Target): Unit = throw new InvalidActionException(this)

  /** Equips a weapon.
   *
   * @throws exceptions.InvalidActionException if the source can't equip weapons.
   */
  def performEquip(e: EquipWeapon, t: Target): Unit = throw new InvalidActionException(this)

  /** Executes an action on a target, after checking that this source supports its kind.
   *
   * An action also counts as supported if it is a subclass of a possible action.
   *
   * @param action the action to execute.
   * @param target the receiver of the action.
   * @throws exceptions.InvalidActionException if the action is not among the possible actions.
   */
  def execute(action: Action, target: Target): Unit = {
    if (!this.getPossibleActions.exists(_.isAssignableFrom(action.getClass)))
      throw new InvalidActionException(this)
    action.execute(this, target)
  }
}
