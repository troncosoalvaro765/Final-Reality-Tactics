package cl.uchile.dcc
package items.potions

import cl.uchile.dcc.entities.characters.Character

/** A common potion that raises the defense of the character by 15% of its current defense.
 * Its effects stack.
 *
 * @param name the name of the potion.
 */
class Strength(override val name: String) extends APotion(name) {
  // Increases defense by 15%
  override def useOn(target: Character): Unit =
    target.setDefense(target.getDefense * 0.15)
}
