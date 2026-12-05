package cl.uchile.dcc
package factories.weapons

import items.weapons.*
import items.weapons.basic.*
import items.weapons.magical.*

/** Creates weapons of the requested type.
 *
 * Clients: the game controller.
 */
trait WeaponFactoryTrait {
  /** Creates a weapon of the given type.
   *
   * @param kind        the type of weapon to create.
   * @param name        the name of the weapon.
   * @param damage      the attack points of the weapon.
   * @param weight      the weight of the weapon.
   * @param magicDamage the magic attack points; only used by magical weapons (wands and staffs).
   * @return a new weapon.
   */
  def create(kind: WeaponType, name: String, damage: Int, weight: Double, magicDamage: Int = 0): Weapon
}

