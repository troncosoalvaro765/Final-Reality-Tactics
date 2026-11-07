package cl.uchile.dcc
package items.weapons.basic

import items.weapons.AWeapon

class NoWeapon(val name: String) extends AWeapon {
  // I made this class just so I didn't have to deal with Option[Weapon] :P
  // Maybe I'll change it later
  val damage: Int = 0
  val weight: Double = 0
}
