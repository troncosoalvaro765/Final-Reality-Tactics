package cl.uchile.dcc
package controller

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity

import scala.collection.mutable.{ArrayBuffer, Set}

// Since many important implementations are in the turnScheduler, the controller must have acces to it

class GameController(private var players: ArrayBuffer[Player]) {
  // To create a scheduler we have to obtain the entities from every player
  // To be implemented
  var scheduler: TurnScheduler = new TurnScheduler(???, ???)
  
  def getCurrentEntity: Entity = scheduler.getCurrentEntity
  
  def getAvailableActions(source: Source): Set[Class[_ <: Action]] = source.possibleActions
  
  def executeAction(source: Source, action: Action, target: Target):Unit = {
    source.doAction(action, target)
  }
  
  def restartGameState(): Unit = {
    // The only thing that I can think of right now is to create a new scheduler
    scheduler = ???
  }
}
