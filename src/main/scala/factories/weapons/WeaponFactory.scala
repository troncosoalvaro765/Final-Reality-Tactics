package cl.uchile.dcc
package factories.weapons

import items.weapons.*
import items.weapons.basic.*
import items.weapons.magical.*

/** Standard weapon factory.
 *
 * Creates the weapon class that matches the requested [[WeaponType]]. Only wands and staffs use
 * the magic attack points; the other types ignore them.
 */
class WeaponFactory extends WeaponFactoryTrait {

  override def create(kind: WeaponType, name: String, damage: Int, weight: Double,
                      magicDamage: Int = 0): Weapon =
    kind match {
      case SwordType => new Sword(name, damage, weight)
      case DaggerType => new Dagger(name, damage, weight)
      case BowType => new Bow(name, damage, weight)
      case WandType => new Wand(name, damage, weight, magicDamage)
      case StaffType => new Staff(name, damage, weight, magicDamage)
    }
}