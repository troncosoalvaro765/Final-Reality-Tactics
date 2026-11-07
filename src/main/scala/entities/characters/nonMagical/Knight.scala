package cl.uchile.dcc
package entities.classes.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.classes.Character
import cl.uchile.dcc.items.weapons.basic.Sword
import cl.uchile.dcc.map.Tile

class Knight (override val name: String, currentTile: Tile) extends Character(name, currentTile) {
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían valiar)
  var hp: Int = 1
  var defense: Double = 1.0
  var weight: Double = 2.0
  var weapon: Weapon = new Sword("Basic Sword")
}
