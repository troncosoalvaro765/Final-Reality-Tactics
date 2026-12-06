package cl.uchile.dcc
package entities

import cl.uchile.dcc.actions.spells.{Meteor, Spell, Thunder}
import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Targets.{AttackTarget, SpellTarget}
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.{EquipWeapon, UsePotion}
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.items.weapons.Weapon
import cl.uchile.dcc.map.Tile

/** Anything that takes part in combat: a character or an enemy.
 *
 * An entity is a [[actions.actionSystem.Source]] of actions and a target of attacks and spells.
 * It has health points, defense, weight, an action bar that decides its turn, and stands on a
 * tile of the map.
 */
trait Entity extends Source with AttackTarget with SpellTarget {

  // Getters

  /** The name of the entity. */
  def getName: String

  /** The current health points. */
  def getHp: Int

  /** The current defense points. */
  def getDefense: Double

  /** The weight, which determines how fast the entity reaches its turn. */
  def getWeight: Double

  /** The tile where the entity stands. */
  def getCurrentTile: Tile

  /** The current points of the action bar. */
  def getActionBar: Double

  /** The points the action bar must reach for the entity to get its turn. */
  def getActionBarMax: Double

  /** True if the unit has no health points left. */
  def isDefeated: Boolean

  // Setters

  /** Raises the action bar by the given amount. */
  def raiseActionBar(k: Double): Unit

  /** Empties the action bar, after the entity has finished its turn. */
  def resetActionBar: Unit

  /** Changes the health by a signed amount, keeping it between 0 and the maximum. */
  def setHp(amount: Int): Unit

  /** Changes the defense by a signed amount. */
  def setDefense(amount: Double): Unit
  
  // Perform
  def performAttack(a: Attack, t: Target): Unit

  /** Moves the unit to an adjacent tile. */
  def moveTo(target: Tile): Unit

  // All Entities can receive an attack (spells are declared in Target)
  def receiveAttack(attack: Attack, damage: Int): Unit
  
}