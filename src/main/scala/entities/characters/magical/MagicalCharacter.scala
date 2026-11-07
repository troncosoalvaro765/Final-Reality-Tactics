package cl.uchile.dcc
package entities.characters.magical

import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}

abstract class MagicalCharacter(override val name: String, currentTile: Tile, var maxMana: Double = 1, override val maxHp: Int = 1) 
  extends Character(name, currentTile) {
  var mana: Double = maxMana / 2

  allowedWeapons += classOf[Wand]
  allowedWeapons += classOf[Staff]
  
  def getMaxMana: Double = maxMana
  
  def setMana(amount: Double): Unit =
    mana += amount
  
  // Magical characters are able to cast spells
  def doAction(action: Spell, target: Target): Unit = ???
}
