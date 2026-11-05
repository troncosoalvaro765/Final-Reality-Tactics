package cl.uchile.dcc
package controller

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.controller.actionSystem.Target
import cl.uchile.dcc.entities.Entity

import scala.collection.mutable.ArrayBuffer

// Since many important implementations are in the turnScheduler, the controller must have acces to it

class GameController(private var players: ArrayBuffer[Player]) {
  // To create a scheduler we have to obtain the entities from every player
  // To be implemented
  val scheduler: TurnScheduler = new TurnScheduler(entities, enemies)
  
  def getCurrentEntity: Entity = scheduler.getCurrentEntity
  
  def getAvailableActions(entity: Entity): Map[String, Action] = entity.getPossibleActions
  
  def executeAction(entity: Entity, action: Action, target: Target) = {
    entity.doAction(action, target)
  }
  
  def restartGameState(): Unit = {
    // The only thing that I can think of right now is to create a new scheduler
    scheduler = ???
  }
}
