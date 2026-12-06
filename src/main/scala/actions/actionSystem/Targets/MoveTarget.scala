package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.standardActions.Move

import cl.uchile.dcc.actions.actionSystem.Target

/** A target that supports moves: its [[Target.receiveMove]] is mandatory. */
trait MoveTarget extends Target {
  
  def receiveMove(m: Move): Unit
}
