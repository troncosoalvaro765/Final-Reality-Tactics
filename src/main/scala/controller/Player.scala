package cl.uchile.dcc
package controller

import entities.Entity

class Player(private val name: String) {
  // Conjunto con unidades (No se deben repetir)
  private var entities: Set[Entity] = Set()
  
  def isDefeated: Boolean =
    for (entity <- entities) {
      // If the player has an entity alive then it's not defeated
      if entity.getHp > 0 then { 
        return false
      }
    }
    true    
  
  // Getters
  def getName: String = name
  
  def getEntities: Set[Entity] = entities
  
}
