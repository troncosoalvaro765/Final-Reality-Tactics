package cl.uchile.dcc
package items.weapons.magical

import entities.Entity
import items.weapons.{AMagicalWeapon, AWeapon}

class Staff(val name: String) extends AMagicalWeapon {
  val damage: Int = 1
  val weight: Double = 1.0
  val magicDamage: Int = 1
}
