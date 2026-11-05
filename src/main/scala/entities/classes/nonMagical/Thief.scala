package cl.uchile.dcc
package entities.classes

import cl.uchile.dcc.items.Item
import cl.uchile.dcc.items.weapons.{Dagger, Weapon}

class Thief extends AEntityClass {
  // Starting values for the class
  val name: String = "Thief"
  val hp: Int = 1
  val defense: Int = 1
  val weight: Double = 1.0
  val weapon: Weapon = new Dagger("Basic Dagger")
}
