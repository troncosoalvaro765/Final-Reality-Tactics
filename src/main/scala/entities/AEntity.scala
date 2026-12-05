package cl.uchile.dcc
package entities

import items.weapons.Weapon

import cl.uchile.dcc.exceptions.{DefeatedEntityException, GameplayExceptions, InvalidMoveException, NoHealthException}
import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import cl.uchile.dcc.actions.spells.{Meteor, Spell, Thunder}
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.map.Tile

import scala.collection.mutable
import scala.collection.mutable.Set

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
    hp += math.max(0, math.min(maxHp, hp + amount))

  def setDefense(amount: Double): Unit =
    defense += amount

  // every entity is registered on its starting tile
  currentTile.addEntity(this)


  // ACTIONS
  // These are actions every Entity can perform
  val possibleActions: mutable.Set[Class[_ <: Action]] = mutable.Set(classOf[Move], classOf[Attack])

  // Specific entities or classes may be able to perform more, but never fewer actions
  def getPossibleActions: Set[Class[_ <: Action]] = possibleActions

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

  def checkCanAct(): Unit =
    if (isDefeated) throw NoHealthException(this)

  override def checkCanReceiveAction(): Unit =
    if (isDefeated) throw DefeatedEntityException(this)

  /** A defeated unit no longer stands on the map. */
  protected def leaveMapIfDefeated(): Unit =
    if (isDefeated) currentTile.removeEntity(this)
}
