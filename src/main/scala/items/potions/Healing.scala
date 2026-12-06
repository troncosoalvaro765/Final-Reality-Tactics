package cl.uchile.dcc
package items.potions

import entities.characters.Character

/** A common potion that restores 20% of the maximum health of the character, never going
 * above the maximum.
 *
 * @param name the name of the potion.
 */
class Healing(override val name: String) extends APotion(name) {
  // Heals 20% of max hp
  override def useOn(target: Character): Unit =
    target.setHp((target.getMaxHp * 0.2).toInt)
}
