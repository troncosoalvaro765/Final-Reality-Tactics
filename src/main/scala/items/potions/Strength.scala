package cl.uchile.dcc
package items.potions

import cl.uchile.dcc.entities.characters.Character

class Strength(override val name: String) extends APotion(name) {
  // Increases defense by 15%
  def useOn(target: Character): Unit =
    target.setDefense(target.getDefense * 0.15)
}
