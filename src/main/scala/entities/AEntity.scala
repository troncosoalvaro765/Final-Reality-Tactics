package cl.uchile.dcc
package entities

import items.weapons.Weapon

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
}
