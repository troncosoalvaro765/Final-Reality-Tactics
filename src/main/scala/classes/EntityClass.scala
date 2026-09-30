package cl.uchile.dcc
package classes

import items.weapons.Weapon

trait EntityClass {
  val name: String
  val hp: Int
  val defense: Int
  val weight: Double
  val weapon: Weapon

  def getName: String
  def getHp: Int
  def getDefense: Int
  def getWeight: Double
  def getWeapon: Weapon
}
