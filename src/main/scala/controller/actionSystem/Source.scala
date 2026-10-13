package cl.uchile.dcc
package controller

import actions.Action

trait Source {
  val name: String
  var possibleActions: Set[Action]

  def getAction(actionName: String): Boolean
  def doAction(action: Action, target: Target): Unit
}
