package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.Wand
import cl.uchile.dcc.map.Tile

class Archer (name: String, currentTile: Tile) extends Character(name, currentTile) {
  // Starting values of the class
  var defense: Double = 1.0
  var weight: Double = 1.0
  var weapon: Weapon = new Bow("Basic Bow")

  allowedWeapons += classOf[Bow]
  allowedWeapons += classOf[Sword]
  allowedWeapons += classOf[Wand]
  
}
