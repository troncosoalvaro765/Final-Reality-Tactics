package cl.uchile.dcc
package items.potions

import entities.characters.Character

class Healing(override val name: String) extends APotion(name) {
  // Heals 20% of max hp
  override def useOn(target: Character): Unit =
    target.setHp((target.getMaxHp * 0.2).toInt)
}
