package cl.uchile.dcc
package items.potions

import entities.characters.Character

/** A magical potion that raises the damage of the next spell of a mage by 50%. The effect is
 * lost after one successful cast, and drinking another one does not stack it. Non-magical
 * characters can't use it.
 *
 * @param name the name of the potion.
 */
class MagicalStrength(override val name: String) extends APotion(name) {
  /** Multiplier applied to the magic damage of the next spell. */
  val multiplier: Double = 1.5

  override def useOn(target: Character): Unit = target.receiveMagicalStrengthPotion(this)
}