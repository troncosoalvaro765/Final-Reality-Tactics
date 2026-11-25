package cl.uchile.dcc
package controller

import entities.Entity

import cl.uchile.dcc.controller.observer.BaseSubject
import cl.uchile.dcc.entities.characters.Character

import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer

class Player(private val name: String) extends BaseSubject {
  // A Set for entities, since there shouldn't be any repeated ones
  private var entities: ArrayBuffer[Character] = ArrayBuffer()
  
  // Setters
  def addCharacter(char: Character): Unit =
    entities += char  
  
  def isDefeated: Boolean =
    for (character <- entities) {
      // If the player has a single entity alive then it's not defeated
      if character.getHp > 0 then { 
        return false
      }
    }
    true    
  
  // Getters
  def getName: String = name
  
  def getEntities: ArrayBuffer[Character] = entities
  
}
