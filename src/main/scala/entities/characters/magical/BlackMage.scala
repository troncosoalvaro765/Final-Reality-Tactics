package cl.uchile.dcc
package entities.characters.magical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.items.weapons.magical.Wand
import cl.uchile.dcc.map.Tile

class BlackMage (override val name: String, currentTile: Tile, maxMana: Int) 
  extends MagicalCharacter(name, currentTile, maxMana) {
  // Starting values of the class
  var defense: Double = 1.0
  var weight: Double = 1.0
  var weapon: Weapon = new Wand("Basic Wand")
  
  def performMeteor(spell: Spell, target: Target) = {
    // hace algo
  }
  
  def performThunder(spell: Spell, target: Target) = {
    // tira un rayo
  }
}
