package cl.uchile.dcc
package entities.classes

import items.weapons.{Bow, Weapon}
import items.Item

class Archer extends AEntityClass {
  // Starting values of the class
  val name: String = "Archer"
  val hp: Int = 1
  val defense: Int = 1
  val weight: Double = 1.0
  val weapon: Weapon = new Bow("Basic Bow")
}
