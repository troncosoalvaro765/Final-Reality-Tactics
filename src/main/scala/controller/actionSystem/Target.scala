package cl.uchile.dcc
package controller.actionSystem

import actions.Action

trait Target {
  // A target can be an entity, an item, or a tile
  // Since they dont really share methods, The abstract class will be empty for now
  
  def doRecievedAction(action: Action): Unit
}
