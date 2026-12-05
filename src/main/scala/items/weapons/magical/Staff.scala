package cl.uchile.dcc
package items.weapons.magical

import entities.Entity
import cl.uchile.dcc.entities.characters.Character
import items.weapons.{MagicalWeapon, AWeapon}

class Staff(val name: String, val damage: Int, val weight: Double, val magicDamage: Int) extends MagicalWeapon {

  def equipTo(character: Character): Unit = character.equipStaff(this)
}
