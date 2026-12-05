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

trait Entity extends Source with AttackTarget with SpellTarget {
  val name: String
  var hp: Int
  var defense: Double
  var weight: Double
  
  var actionBar: Double   // Action bar must be handled by the scheduler!!
  var currentTile: Tile

  // Getters
  def getName: String
  def getHp: Int
  def getDefense: Double
  def getWeight: Double
  def getCurrentTile: Tile
  
  def getActionBar: Double
  def getActionBarMax: Double

  // Setters
  def raiseActionBar(k: Double): Unit
  def resetActionBar: Unit

  def setHp(amount: Int): Unit
  def setDefense(amount: Double): Unit
  def setCurrentTile(tile: Tile): Unit
  
  // Perform
  def performAttack(a: Attack, t: Target): Unit
  def performMove(m: Move, t: Target): Unit

  // All Entities can receive an attack or a spell (Meteor and Thunder)
  def receiveAttack(attack: Attack, damage: Int): Unit
  def receiveMeteor(attack: Meteor): Unit
  def receiveThunder(attack: Thunder): Unit
  
}