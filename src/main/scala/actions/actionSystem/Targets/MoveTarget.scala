package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.standardActions.Move

import cl.uchile.dcc.actions.actionSystem.Target

trait MoveTarget extends Target {
  
  def receiveMove(m: Move): Unit
}
