package cl.uchile.dcc
package controller

import actions.Action

trait Target {
  def doRecievedAction(action: Action): Unit
}
