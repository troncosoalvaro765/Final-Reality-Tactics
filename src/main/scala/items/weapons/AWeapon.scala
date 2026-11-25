package cl.uchile.dcc
package items.weapons

import items.Item
import entities.Entity

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.entities.characters.nonMagical.Knight

abstract class AWeapon extends Weapon {

  var owner: Option[Entity] = None
  
  override def getOwner: Entity = ??? // This is temporary
  override def getName: String = name
  override def getAtk: Int = damage
  override def getWeight: Double = weight

  override def setOwner(assignedOwner: Entity): Unit = {
    owner = Some(assignedOwner)
  }
  
}
