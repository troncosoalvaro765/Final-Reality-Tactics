package cl.uchile.dcc
package actions.standardActions

import actions.Action
import map.Tile

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity

class Move(val name: String, val entity: Entity, val targetTile: Tile) extends Action {

  override def execute(source: Source, target: Target): Unit =
    source.performMove(this, target)
}
