package cl.uchile.dcc
package classes.magicClasses

import classes.magicClasses.MagicalClass
import items.Item
import items.weapons.{Staff, Weapon}

class WhiteMage extends MagicalClass {
  // Starting values of the class
  val name: String = "White Mage"
  val hp: Int = 1
  val defense: Int = 1
  val mana: Int = 1
  val weight: Double = 1.0
  val weapon: Weapon = new Staff("Basic Staff")
}