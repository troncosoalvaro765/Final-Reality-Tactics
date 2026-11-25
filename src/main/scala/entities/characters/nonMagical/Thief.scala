package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.Wand
import cl.uchile.dcc.map.Tile

class Thief (override val name: String, currentTile: Tile) extends Character(name, currentTile) {
  // Starting values for the class
  var defense: Double = 1.0
  var weight: Double = 1.0
  var weapon: Weapon = new Dagger("Basic Dagger")

  allowedWeapons += classOf[Dagger]
  allowedWeapons += classOf[Sword]
}
