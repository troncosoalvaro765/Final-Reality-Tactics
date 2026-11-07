package cl.uchile.dcc
package entities.classes.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.classes.Character
import cl.uchile.dcc.items.weapons.basic.Dagger
import cl.uchile.dcc.map.Tile

class Thief (override val name: String, currentTile: Tile) extends Character(name, currentTile) {
  // Starting values for the class
  var hp: Int = 1
  var defense: Double = 1.0
  var weight: Double = 1.0
  var weapon: Weapon = new Dagger("Basic Dagger")
}
