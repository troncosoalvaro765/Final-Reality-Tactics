package cl.uchile.dcc
package items.potions

import entities.characters.Character

class MagicalStrength(override val name: String) extends APotion(name) {
  /** Multiplier applied to the magic damage of the next spell. */
  val multiplier: Double = 1.5

  override def useOn(target: Character): Unit = target.receiveMagicalStrengthPotion(this)
}