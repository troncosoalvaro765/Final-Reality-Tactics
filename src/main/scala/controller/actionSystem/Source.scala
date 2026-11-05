package cl.uchile.dcc
package controller.actionSystem

import actions.Action

trait Source {
  // For now, a source can only be an entity
  val name: String
  var possibleActions: Map[String, Action]

  def getPossibleActions: Map[String, Action] 
  def getAction(name: String): Action
  def doAction(action: Action, target: Target): Unit
}
