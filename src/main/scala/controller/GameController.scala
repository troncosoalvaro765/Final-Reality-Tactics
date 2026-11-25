package cl.uchile.dcc
package controller

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.controller.observer.{Observer, Subject}
import cl.uchile.dcc.entities.{Enemy, Entity}
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.exceptions.DefeatedSignal

import scala.collection.mutable.{ArrayBuffer, Set}

// Since many important implementations are in the turnScheduler, the controller must have access to it

class GameController(private var players: ArrayBuffer[Player], private var enemyList: ArrayBuffer[Enemy]) extends Observer {
  // To create a scheduler we have to obtain the entities from every player

  var characterList: ArrayBuffer[Character] = ArrayBuffer()
  for player <- players do
    characterList ++ player.getEntities
  
  var scheduler: TurnScheduler = new TurnScheduler(characterList, enemyList)

  def getCurrentEntity: Entity = scheduler.getCurrentEntity
  
  def getAvailableActions(source: Source): Set[Class[_ <: Action]] = source.possibleActions
  
  def executeAction(source: Source, action: Action, target: Target):Unit = {
    source.doAction(action, target)
  }
  
  def restartGameState(): Unit = {
    // In order to restart a new scheduler is created
    scheduler = new TurnScheduler(characterList, enemyList)
  }
  
  // response must contain bring a player if it was defeated
  override def update(subject: Subject, response: Any): Unit =
    if response.isInstanceOf[Player] then
      val player = response.asInstanceOf[Player]
      throw new DefeatedSignal(player)
}
