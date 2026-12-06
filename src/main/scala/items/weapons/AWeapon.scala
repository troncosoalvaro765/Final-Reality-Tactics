package cl.uchile.dcc
package items.weapons

import items.Item
import entities.Entity

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.entities.characters.nonMagical.Knight

/** Base class of the common weapons: it is not magical, has no magic attack points and keeps
 * track of its owner. */
abstract class AWeapon extends Weapon {

  var owner: Option[Entity] = None
  override val isMagical: Boolean = false

  override def getOwner: Option[Entity] = owner
  override def getDamage: Int = damage
  override def getWeight: Double = weight

  override def getMagicDamage: Int = 0

  override def setOwner(assignedOwner: Entity): Unit = {
    owner = Some(assignedOwner)
  }
  
}
