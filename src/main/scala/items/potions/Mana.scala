package cl.uchile.dcc
package items.potions


import cl.uchile.dcc.entities.characters.magical.MagicalCharacter
import entities.characters.Character

class Mana(override val name: String) extends APotion(name) {
  /** Percentage of the maximum mana that is restored. */
  val restoreFraction: Double = 0.3
  override def useOn(target: Character): Unit = target.receiveManaPotion(this)
}
