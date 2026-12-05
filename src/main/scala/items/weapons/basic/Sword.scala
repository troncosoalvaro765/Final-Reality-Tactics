package cl.uchile.dcc
package items.weapons.basic

import entities.Entity
import cl.uchile.dcc.entities.characters.Character
import items.weapons.AWeapon

class Sword(val name: String, val damage: Int, val weight: Double) extends AWeapon {

  def equipTo(character: Character): Unit = character.equipSword(this)
}
