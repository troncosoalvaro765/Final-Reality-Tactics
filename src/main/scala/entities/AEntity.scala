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

abstract class AEntity (val name: String, var currentTile: Tile, val maxHp: Int = 1) extends Entity {
  var hp: Int = maxHp

  def isDefeated: Boolean =
    hp <= 0

  // Getters
  def getName: String = name
  def getHp: Int = hp
  def getDefense: Double = defense
  def getWeight: Double = weight
  def getCurrentTile: Tile = currentTile

  def getActionBar: Double = actionBar
  def getActionBarMax: Double = actionBar

  // Setters
  def raiseActionBar(k: Double): Unit =
    actionBar += k
  def resetActionBar: Unit =
    actionBar = 0

  def setHp(amount: Int): Unit =
    hp += amount
  def setDefense(amount: Double): Unit =
    defense += amount
  def setCurrentTile(tile: Tile): Unit =
    currentTile = tile


  // ACTIONS
  // These are actions every Entity can perform
  var possibleActions: Set[Class[_ <: Action]] = Set(classOf[Move], classOf[Attack])
  // I made it a map because an entity might have multiple different attacks or ways to move

  // Specific entities or classes may be able to perform more, but never fewer actions
  def getPossibleActions: Set[Class[_ <: Action]] = possibleActions

  def getAction(action: Class[_ <: Action]): Option[Class[? <: Action]] = possibleActions.find(_ == action)
  
  // this method is only used if the action is a move
  override def performMove(m: Move, t: Target): Unit =
    ???
  
  // All entities can receive an attack or a spell
  // This method only accepts Attack class actions
  override def receiveAttack(attack: Attack, damage: Int): Unit =
    setHp(-damage + defense.toInt)

  override def receiveMeteor(meteor: Meteor): Unit =
    // Reduces target hp by magicDamage of the caster, calculated through casterBonus
    this.setHp( -meteor.getCasterBonus.asInstanceOf[Int])

  override def receiveThunder(thunder: Thunder): Unit =
    // Reduces target hp by magicDamage of the caster, calculated through casterBonus
    this.setHp(-thunder.getCasterBonus.asInstanceOf[Int])
  
  
  // EXCEPTIONS

  def checkCanAct(): Unit =
    if (hp <= 0) throw NoHealthException(this)

  override def checkCanReceiveAction(): Unit =
    if (isDefeated) throw DefeatedEntityException(this)

  def moveTo(target: Tile): Unit = {
    checkCanAct()
    val opt: Option[Tile] = Some(target)
    if (!currentTile.adjacentTiles.exists(opt.contains))
      throw InvalidMoveException(currentTile, target)
    currentTile = target
  }
}
