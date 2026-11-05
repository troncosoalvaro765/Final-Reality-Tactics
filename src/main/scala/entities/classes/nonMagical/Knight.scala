package cl.uchile.dcc
package entities.classes

import cl.uchile.dcc.items.Item
import cl.uchile.dcc.items.weapons.{Sword, Weapon}

class Knight extends AEntityClass{
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían valiar)
  val name: String = "Knight"
  val hp: Int = 1
  val defense: Int = 1
  val weight: Double = 2.0
  val weapon: Weapon = new Sword("Basic Sword")
}
