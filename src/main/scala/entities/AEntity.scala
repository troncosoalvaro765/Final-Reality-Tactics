package cl.uchile.dcc
package entities

import items.weapons.Weapon

import cl.uchile.dcc.exceptions.{DefeatedEntityException, InvalidActionException, InvalidMoveException, NoHealthException}
import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import cl.uchile.dcc.actions.spells.{Meteor, Spell, Thunder}
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.map.Tile

import scala.collection.mutable
import scala.collection.mutable.Set

/** Base class of the entities, with the behavior they share.
 *
 * The entity registers itself on its starting tile when it is created. Health is kept between
 * 0 and `maxHp`, and a defeated entity leaves the map.
 *
 * @param name        the name of the entity.
 * @param currentTile the tile where the entity starts.
 * @param maxHp       the maximum health points; the entity starts with all of them.
 * @param defense     the defense points.
 * @param weight      the weight.
 */
abstract class AEntity (val name: String,
                        private var currentTile: Tile,
                        val maxHp: Int,
                        private var defense: Double,
                        private val weight: Double) extends Entity {

  private var hp: Int = maxHp
  private var actionBar: Double = 0


  def isDefeated: Boolean =
    hp <= 0

  // Getters
  def getName: String = name
  def getHp: Int = hp
  def getDefense: Double = defense
  def getWeight: Double = weight
  def getCurrentTile: Tile = currentTile

  def getActionBar: Double = actionBar

  // Setters
  def raiseActionBar(k: Double): Unit =
    actionBar += k
  def resetActionBar: Unit =
    actionBar = 0

  def setHp(amount: Int): Unit =
    hp = math.min(math.max(0, hp + amount), maxHp)

  def setDefense(amount: Double): Unit =
    defense += amount

  // every entity is registered on its starting tile
  currentTile.addEntity(this)


  // ACTIONS
  // These are actions every Entity can perform

  /** The classes of action every entity can execute: moving and attacking. Subclasses add more. */
  val possibleActions: mutable.Set[Class[_ <: Action]] = mutable.Set(classOf[Move], classOf[Attack])

  possibleActions += classOf[Move]

  // Specific entities or classes may be able to perform more, but never fewer actions
  def getPossibleActions: Set[Class[_ <: Action]] = possibleActions

  /** Finds an action class among the ones this entity can execute, or None if it can't. */
  def getAction(action: Class[_ <: Action]): Option[Class[? <: Action]] = possibleActions.find(_ == action)

  /** Moves to an adjacent tile, updating both tiles.
   *
   * Everything is validated before anything changes, so a failed move leaves the state intact.
   *
   * @throws NoHealthException if the unit is knocked out.
   * @throws InvalidMoveException if the target is not adjacent to the current tile.
   */
  def moveTo(target: Tile): Unit = {
    checkCanAct()
    if (!currentTile.isAdjacentTo(target)) throw InvalidMoveException(currentTile, target)
    currentTile.removeEntity(this)
    target.addEntity(this)
    currentTile = target
  }

  /** Moves the entity by delivering the move to its target (normally a tile).
   *
   * @throws exceptions.NoHealthException if the entity is knocked out.
   * @throws exceptions.InvalidActionException if the move belongs to another entity.
   */
  override def performMove(move: Move, target: Target): Unit = {
    checkCanAct()
    if (move.entity ne this) throw InvalidActionException(this)
    target.receiveMove(move)
  }
  
  // All entities can receive an attack or a spell
  // This method only accepts Attack class actions
  override def receiveAttack(attack: Attack, damage: Int): Unit =
    setHp(- math.max(0.0, damage - defense).toInt)
    leaveMapIfDefeated() // a defeated unit no longer stands on the map

  override def receiveMeteor(meteor: Meteor): Unit =
    // Reduces target hp by magicDamage of the caster, calculated through casterBonus
    this.setHp(- math.max(0.0, meteor.getCasterBonus).toInt)
    leaveMapIfDefeated() // a defeated unit no longer stands on the map

  override def receiveThunder(thunder: Thunder): Unit =
    // Reduces target hp by magicDamage of the caster, calculated through casterBonus
    this.setHp(- math.max(0.0, thunder.getCasterBonus).toInt)
    leaveMapIfDefeated() // a defeated unit no longer stands on the map
  
  // EXCEPTIONS (and others)

  /** Checks that the entity is able to act.
   *
   * @throws exceptions.NoHealthException if the entity is knocked out.
   */
  def checkCanAct(): Unit =
    if (isDefeated) throw NoHealthException(this)

  override def checkCanReceiveAction(): Unit =
    if (isDefeated) throw DefeatedEntityException(this)

  /** A defeated unit no longer stands on the map. */
  protected def leaveMapIfDefeated(): Unit =
    if (isDefeated) currentTile.removeEntity(this)
}
