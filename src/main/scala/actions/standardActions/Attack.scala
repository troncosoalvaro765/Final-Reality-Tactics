package cl.uchile.dcc
package actions.standardActions

import actions.Action
import actions.itemActions.{AbstractItemAction, ItemAction}
import items.Item

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity

/** The action of attacking another entity.
 *
 * The damage is not stored here: it is the attack points of the attacker, which the source
 * passes to the target when the attack is performed.
 *
 * @param name the name of the action.
 */
class Attack(val name: String) extends Action {
  
  override def execute(source: Source, target: Target): Unit =
    source.performAttack(this, target)
}
