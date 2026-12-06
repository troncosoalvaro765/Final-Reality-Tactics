package cl.uchile.dcc
package actions

import actions.actionSystem.{Source, Target}

/** An operation that a [[actionSystem.Source]] can execute on a [[actionSystem.Target]].
 *
 * An action only identifies what the source wants to do. The behavior is split between the two
 * sides through double dispatch: the action calls the `perform` method of the source that
 * matches its kind, and the source in turn calls the `receive` method of the target.
 */
trait Action {
  /** The name of the action. */
  val name: String

  /** Delivers this action to the `perform` method of the source that matches its kind.
   *
   * The default does nothing; each kind of action overrides it.
   *
   * @param source the entity executing the action.
   * @param target the receiver of the action.
   */
  def execute(source: Source, target: Target): Unit = ()
}
