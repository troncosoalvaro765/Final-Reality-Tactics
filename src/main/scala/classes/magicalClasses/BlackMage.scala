package cl.uchile.dcc
package classes.magicClasses

import classes.magicClasses.MagicalClass
import items.Item
import items.weapons.{Wand, Weapon}

class BlackMage extends MagicalClass {
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían variar)
  val name: String = "Black Mage"
  val hp: Int = 1
  val defense: Int = 1
  val mana: Int = 1
  val weight: Double = 1.0
  val weapon: Weapon = new Wand("Basic Wand")
}
