package cl.uchile.dcc
package controller.actionSystem

import actions.itemActions.EquipWeapon
import actions.{Action, Attack, Move}
import controller.actionSystem.{Source, Target}

abstract class ASource extends Source {

  // These are actions every Source can perform
  var possibleActions: Map[String, Action] =
    Map("Move" -> new Move("Move"),
        "Attack" -> new Attack("Attack"),
        "Equip Weapon" -> new EquipWeapon("Equip Weapon"))
  // I made it a map because an entity might have multiple different attacks or ways to move

  // Specific entities or classes may be able to perform more, but never fewer actions
  override def getPossibleActions: Map[String, Action] = possibleActions
  override def getAction(name: String): Action = possibleActions(name)

  def doAction(action: Action, target: Target): Unit = {
    target.doRecievedAction(action)
  }

}
