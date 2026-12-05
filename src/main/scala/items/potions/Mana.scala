package cl.uchile.dcc
package items.potions


import cl.uchile.dcc.entities.characters.magical.MagicalCharacter

class Mana(override val name: String) extends APotion(name) {
  // Restores 30% of max mana
  def useOn(target: MagicalCharacter): Unit =
    target.setMana((target.getMaxMana * 0.3).toInt)
}
