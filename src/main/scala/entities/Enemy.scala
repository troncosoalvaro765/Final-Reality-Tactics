package cl.uchile.dcc
package entities

import actions.Action
import actions.spells.Spell
import actions.standardActions.{Attack, Move}
import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile
import cl.uchile.dcc.actions.actionSystem.{Source, Target}

class Enemy(override val name: String, currentTile: Tile) extends AEntity(name, currentTile)
  with Source with Target {
  
  var defense: Double = ???
  var weight: Double = ???

  var actionBarMax: Double = weight
  var actionBar: Double = 0
  
}