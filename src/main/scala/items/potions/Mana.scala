package cl.uchile.dcc
package items.potions

import entities.characters.{Character, MagicalCharacter}

class Mana(override val name: String) extends APotion(name) {
  /** Percentage of the maximum mana that is restored. */
  val restoreFraction: Double = 0.3
  override def useOn(target: Character): Unit = target.receiveManaPotion(this)
}
