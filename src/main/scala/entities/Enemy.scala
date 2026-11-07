package cl.uchile.dcc

import actions.spells.Spell
import actions.standardActions.{Attack, Move}
import controller.actionSystem.{Source, Target}
import items.Item

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.controller.actionSystem.Target
import cl.uchile.dcc.entities.AEntity
import cl.uchile.dcc.items.weapons.Weapon
import cl.uchile.dcc.map.Tile

class Enemy(override val name: String, currentTile: Tile) extends AEntity(name, currentTile)
  with Source with Target {
  
  var hp: Int = ???
  var defense: Double = ???
  var weight: Double = ???

  var actionBarMax: Double = weight
  var actionBar: Double = 0
  
}