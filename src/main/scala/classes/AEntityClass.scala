package cl.uchile.dcc
package classes

import items.Item

import items.weapons.Weapon

abstract class AEntityClass extends EntityClass {
  override def getName: String = name
  override def getHp: Int = hp
  override def getDefense: Int = defense
  override def getWeight: Double = weight
  override def getWeapon: Weapon = weapon
}
