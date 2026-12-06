package cl.uchile.dcc
package items.weapons.magical

import entities.Entity
import cl.uchile.dcc.entities.characters.Character
import items.weapons.{MagicalWeapon, AWeapon}

/** A magical weapon. Only mages can equip it.
 *
 * @param name        the name of the weapon.
 * @param damage      the attack points.
 * @param weight      the weight.
 * @param magicDamage the magic attack points, used to compute the damage of spells.
 */
class Staff(val name: String, val damage: Int, val weight: Double, val magicDamage: Int) extends MagicalWeapon {

  def equipTo(character: Character): Unit = character.equipStaff(this)
}
