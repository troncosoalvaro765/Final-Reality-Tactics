package cl.uchile.dcc
package controller

import actions.{Action, Attack, Move}
import actions.itemActions.EquipWeapon

import cl.uchile.dcc.controller.actionSystem.{Source, Target}

abstract class ASource extends Source {

  var possibleActions: Set[Action] = Set(new Move("Move"), new Attack("Attack"),new EquipWeapon("Equip Weapon"))
  
  def getAction(actionName: String): Boolean = possibleActions[actionName]
  
  def doAction(action: Action, target: Target): Unit = {
    target.doRecievedAction(action)
  }

}
