package cl.uchile.dcc
package actions.actionSystem

import actions.standardActions.Attack

trait AttackTarget extends Target{
  def receiveAttack(a: Attack): Unit
}
