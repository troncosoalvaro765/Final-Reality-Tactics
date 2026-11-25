package cl.uchile.dcc
package entities.characters.magical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.items.weapons.magical.Staff
import cl.uchile.dcc.map.Tile

class WhiteMage (override val name: String, currentTile: Tile, maxMana: Int) 
  extends MagicalCharacter(name, currentTile, maxMana){
  // Starting values of the class
  var defense: Double = 1.0
  var weight: Double = 1.0
  var weapon: Weapon = new Staff("Basic Staff")

  def performHeal(spell: Spell, target: Target) = {
    // pum te curo
  }

  def performPurify(spell: Spell, target: Target) = {
    // purifica
  }
}