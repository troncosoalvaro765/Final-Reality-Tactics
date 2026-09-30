package cl.uchile.dcc
package items.weapons

import entities.Entity

import items.Item

trait Weapon extends Item{
  val name: String
  val damage: Int
  val weight: Double
  var owner: Option[Entity]

  def getName: String
  def getAtk: Int
  def getWeight: Double
  def getOwner: Entity
  
  def setOwner(owner: Entity): Unit
}
