package cl.uchile.dcc
package items.weapons.basic

import entities.Entity
import cl.uchile.dcc.entities.characters.Character
import items.weapons.AWeapon

/** A common weapon. Knights, thieves and black mages can equip it.
 *
 * @param name   the name of the weapon.
 * @param damage the attack points.
 * @param weight the weight.
 */
class Dagger(val name: String, val damage: Int, val weight: Double) extends AWeapon {

  def equipTo(character: Character): Unit = character.equipDagger(this)
}
