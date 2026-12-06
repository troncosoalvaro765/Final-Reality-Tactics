package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.actionSystem.Target
import actions.standardActions.Attack

/** A target that supports attacks: its [[Target.receiveAttack]] is mandatory. */
trait AttackTarget extends Target {

  def receiveAttack(a: Attack, d: Int): Unit
}
