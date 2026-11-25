package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.map.Tile

trait Spell(val name: String, val manaCost: Double) extends Action{

  def castOn(entity: Entity): Unit = ()
  def castOn(tile: Tile): Unit = ()

  def validateTarget(target: Entity): Unit
}
