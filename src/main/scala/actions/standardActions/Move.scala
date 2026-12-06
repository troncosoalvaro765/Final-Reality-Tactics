package cl.uchile.dcc
package actions.standardActions

import actions.Action
import map.Tile

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity

/** The action of moving an entity to an adjacent tile.
 *
 * The target of this action is the destination tile.
 *
 * @param name   the name of the action.
 * @param entity the entity that moves; only that entity can execute the move.
 */
class Move(val name: String, val entity: Entity) extends Action {

  override def execute(source: Source, target: Target): Unit =
    source.performMove(this, target)
}
