package cl.uchile.dcc
package entities.classes.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.classes.Character
import cl.uchile.dcc.items.weapons.basic.Bow
import cl.uchile.dcc.map.Tile

class Archer (name: String, currentTile: Tile) extends Character(name, currentTile) {
  // Starting values of the class
  var hp: Int = 1
  var defense: Double = 1.0
  var weight: Double = 1.0
  var weapon: Weapon = new Bow("Basic Bow")
}
