package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.standardActions.Move

trait MoveTarget {
  
  def receiveMove(m: Move): Unit
}
