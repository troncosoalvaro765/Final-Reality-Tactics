package cl.uchile.dcc
package map

import entities.Entity

import cl.uchile.dcc.controller.actionSystem.ATarget

class Tile(val x: Int, val y: Int) extends ATarget { // The tile is initialized with coordinates 
  // The coordinates correspond to the tile's bottom-left corner (Assuming they are a square)
  
  // For now tiles save their adjacent tiles, but maybe ill just get them from map
  var top: Option[Tile] = None
  var left: Option[Tile] = None
  var bottom: Option[Tile] = None
  var right: Option[Tile] = None
  
  // The tile has a list of entities standing on it
  val entList: Set[Entity] = Set()
  
  // Getter for the tile coordinates
  def getCoords: Tuple = (x,y)
  
  def getEntities: Set[Entity] = entList
  
  def updateTile(): Unit = {
    // This method must check if new entities have moved to the tile
    // and if adjacent tiles have changed
    // It seems a bit difficult so I'll leave it unfinished for now
  }
}