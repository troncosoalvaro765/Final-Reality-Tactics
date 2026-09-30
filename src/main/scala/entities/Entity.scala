package cl.uchile.dcc
package entities

import classes.EntityClass

import cl.uchile.dcc.items.weapons.Weapon

trait Entity {
  val name: String
  var hp: Int
  var defense: Int
  var weight: Double
  var weapon: Weapon
  var actionBar: Double

  def getName: String
  def getHp: Int
  def getDefense: Int
  def getWeight: Double
  def getWeapon: Weapon
  
  def getActionBar: Double
  def getActionBarMax: Double
  
  def raiseActionBar(k: Double): Unit
  def resetActionBar: Unit
}