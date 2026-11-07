package cl.uchile.dcc
package controller

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.entities.{Enemy, Entity}

import scala.collection.mutable.ArrayBuffer

class TurnScheduler(private var characterList: ArrayBuffer[Character],
                    private var enemyList: ArrayBuffer[Enemy]) {

  private var entityList: ArrayBuffer[Entity] = characterList ++ enemyList

  // Conversion to Map suggested by Claude
  // The double represents the action bar surplus
  // If the double is > 0 the entity is turn-ready
  private var entityMap: Map[Entity, Double] = {
    entityList.map(v => v -> (v.getActionBarMax - v.getActionBar)).toMap
  }

  // Getters:
  def getEntityList: ArrayBuffer[Entity] = entityList
  
  def getCurrentEntity: Entity = {
    // This gets the entity (key) with the highest value
    // If there's a tie it gets the first one it finds
    val currEnt = entityMap.maxBy(_._2)._1
    currEnt
  }

  def getActionBarMax(entity: Entity): Double = {
    entity.getActionBarMax
  }

  def isActionBarCompleted(entity: Entity): Boolean = {
    if (entityMap(entity) >= 0.0) {
      true
    }
    else {
      false
    }
  }

  // Setters

  def addEntToList(entity: Entity): Unit = {
    entityList += entity
    entityMap = entityMap.updated(entity, entity.getActionBar -  entity.getActionBarMax)
  }

  def removeEntFromList(entity: Entity): Unit = {
    entityList -= entity
    entityMap = entityMap.updated(entity, entity.getActionBar -  entity.getActionBarMax)
  }


  def resetActionBar(entity: Entity): Unit = {
    entity.resetActionBar
    // Updates the value in entityMap
    entityMap = entityMap.updated(entity, entity.getActionBar - entity.getActionBarMax)
  }
  
  def raiseActionBarsBy(k: Double): Unit = {
    for (entity <- entityList) {
      entity.raiseActionBar(k)
    }
  }

  // Method that returns an array with all entities whose
  // action bar was completed in order
  def getReadyEntities: ArrayBuffer[Entity] = {
    // The way to get the array was suggested by Claude
    val readyEntities: ArrayBuffer[Entity] =
      entityMap
        .filter { case (_, v) => v >= 0.0 }
        .toSeq
        .sortBy(-_._2)
        .map(_._1)
        .to(ArrayBuffer)

    readyEntities
  }
}
