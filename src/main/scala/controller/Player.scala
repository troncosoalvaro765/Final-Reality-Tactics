package cl.uchile.dcc
package controller

import entities.Entity

class Player(private val name: String) {
  // Conjunto con unidades (No se deben repetir)
  private var entities: Set[Entity] = Set()
  private var defeated: Boolean = false
  
  // Getters
  def getName: String = name
  
  def getEntities: Set[Entity] = entities
  
  def isDefeated: Boolean = defeated
  
}
