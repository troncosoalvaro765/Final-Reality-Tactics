package cl.uchile.dcc
package items.potions

import entities.characters.{Character, MagicalCharacter}

/** A magical potion that restores 30% of the maximum mana of a mage, never going above the
 * maximum. Non-magical characters can't use it.
 *
 * @param name the name of the potion.
 */
class Mana(override val name: String) extends APotion(name) {
  /** Percentage of the maximum mana that is restored. */
  val restoreFraction: Double = 0.3
  override def useOn(target: Character): Unit = target.receiveManaPotion(this)
}
