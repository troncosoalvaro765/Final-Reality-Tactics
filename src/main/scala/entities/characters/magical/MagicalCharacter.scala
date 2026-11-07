package cl.uchile.dcc
package entities.classes.magical

import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.entities.classes.Character

abstract class MagicalCharacter(override val name: String, currentTile: Tile, var maxMana: Double = 1) 
  extends Character(name, currentTile) {
  var mana: Double = maxMana / 2
  def getMaxMana: Double = maxMana
  
  def setMana(amount: Double): Unit =
    mana += amount
  
  // Magical characters are able to cast spells
  def doAction(action: Spell, target: Target): Unit = ???
}
