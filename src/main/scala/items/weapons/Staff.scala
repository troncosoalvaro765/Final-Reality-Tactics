package cl.uchile.dcc
package items.weapons

import entities.Character

class Staff(override val name: String) extends AbstractWeapon(name) {
  val damage: Int = 1
  val weight: Double = 1.0
  val magicDamage: Int = 1
}
