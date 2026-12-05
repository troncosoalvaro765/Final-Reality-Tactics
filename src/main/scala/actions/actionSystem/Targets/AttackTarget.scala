package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.actionSystem.Target
import actions.standardActions.Attack

trait AttackTarget extends Target {
  def receiveAttack(a: Attack, d: Int): Unit
}
