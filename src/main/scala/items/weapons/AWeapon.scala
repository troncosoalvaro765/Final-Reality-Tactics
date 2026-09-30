package cl.uchile.dcc
package items.weapons

import items.Item
import entities.{Character, Entity}

import classes.Knight

abstract class AWeapon extends Weapon {

  var owner: Option[Entity] = None
  
  override def getOwner: Entity = owner.getOrElse(new Character("None", new Knight)) // This is temporary
  override def getName: String = name
  override def getAtk: Int = damage
  override def getWeight: Double = weight

  override def setOwner(assignedOwner: Entity): Unit = {
    owner = Some(assignedOwner)
  }
}
