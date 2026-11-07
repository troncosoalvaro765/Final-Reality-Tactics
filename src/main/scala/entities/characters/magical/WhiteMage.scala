package cl.uchile.dcc
package entities.classes.magical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.items.weapons.magical.Staff
import cl.uchile.dcc.map.Tile

class WhiteMage (override val name: String, currentTile: Tile, maxMana: Int) 
  extends MagicalCharacter(name, currentTile, maxMana){
  // Starting values of the class
  var hp: Int = 1
  var defense: Double = 1.0
  var weight: Double = 1.0
  var weapon: Weapon = new Staff("Basic Staff")
}