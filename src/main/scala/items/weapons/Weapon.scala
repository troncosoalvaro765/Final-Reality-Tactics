package cl.uchile.dcc
package items.weapons

import entities.Entity
import cl.uchile.dcc.entities.characters.Character
import items.Item

trait Weapon extends Item{
  val name: String
  val damage: Int
  val weight: Double
  var owner: Option[Entity]
  
  val isMagical: Boolean

  def equipTo(character: Character): Unit

  def getName: String
  def getDamage: Int
  def getWeight: Double
  def getOwner: Option[Entity]
  def getMagicDamage: Int
  
  def setOwner(owner: Entity): Unit
}
