package cl.uchile.dcc
package factories.weapons

import items.weapons.*
import items.weapons.basic.*
import items.weapons.magical.*

/** The types of weapon that can be created. */
sealed trait WeaponType {
  /** The class of the weapons of this type, comparable with `Character.allowedWeapons`. */
  def weaponClass: Class[_ <: Weapon]
}

/** Type of a [[items.weapons.basic.Sword]]. */
case object SwordType extends WeaponType { val weaponClass: Class[_ <: Weapon] = classOf[Sword] }
case object DaggerType extends WeaponType { val weaponClass: Class[_ <: Weapon] = classOf[Dagger] }
case object BowType extends WeaponType { val weaponClass: Class[_ <: Weapon] = classOf[Bow] }
case object WandType extends WeaponType { val weaponClass: Class[_ <: Weapon] = classOf[Wand] }
case object StaffType extends WeaponType { val weaponClass: Class[_ <: Weapon] = classOf[Staff] }
