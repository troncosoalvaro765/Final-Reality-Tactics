package cl.uchile.dcc
package controller.actionSystem

import actions.Action

import scala.collection.mutable
import scala.collection.mutable.Set

trait Source {
  // For now, a source can only be an entity
  val name: String
  var possibleActions: mutable.Set[Class[_ <: Action]]

  def getPossibleActions: mutable.Set[Class[_ <: Action]]
  def getAction(action: Class[_ <: Action]): Option[Class[? <: Action]]
  
  def doAction(action: Action, target: Target): Unit
}
