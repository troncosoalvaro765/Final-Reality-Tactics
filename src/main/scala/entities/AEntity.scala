package cl.uchile.dcc
package entities

import items.weapons.Weapon

import cl.uchile.dcc.actions.{Action, Attack, Move}
import cl.uchile.dcc.actions.itemActions.{EquipWeapon, UsePotion}

abstract class AEntity extends Entity {
  // Getters
  override def getName: String = name
  override def getHp: Int = hp
  override def getDefense: Int = defense
  override def getWeight: Double = weight
  override def getWeapon: Weapon = weapon
  
  override def getActionBar: Double = actionBar
  override def getActionBarMax: Double = actionBar
  
  // Setters
  override def raiseActionBar(k: Double): Unit = {
    actionBar += k
  }
  override def resetActionBar: Unit ={
    actionBar = 0
  }
  
  // Receiving an attack 
  override def doRecievedAction(action: Attack): Unit = ??? 
  // This method only accepts Attack class actions
  // this entity should lose hp accordingly
  
}
