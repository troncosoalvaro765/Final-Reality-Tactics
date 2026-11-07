package cl.uchile.dcc
package controller.actionSystem

import actions.Action

import cl.uchile.dcc.actions.itemActions.ItemAction
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.actions.standardActions.{Attack, Move}


trait Target {
  // A target can be an entity, an item, or a tile
  // It must be able to do something with a received action
  def receiveAction(action: Action): Unit
}
