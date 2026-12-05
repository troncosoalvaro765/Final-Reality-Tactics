package cl.uchile.dcc
package map

import entities.Entity

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.actionSystem.Targets.MoveTarget
import cl.uchile.dcc.actions.spells.{Meteor, Spell}
import cl.uchile.dcc.actions.standardActions.Move

import scala.collection.mutable

class Tile(val x: Int, val y: Int) extends MoveTarget { // The tile is initialized with coordinates 
  // The coordinates correspond to the tile's bottom-left corner (Assuming they are a square)
  
  // For now tiles save their adjacent tiles, but maybe ill just get them from map
  var top: Option[Tile] = None
  var left: Option[Tile] = None
  var bottom: Option[Tile] = None
  var right: Option[Tile] = None
  var adjacentTiles: mutable.Set[Option[Tile]] = mutable.Set(top, left, bottom, right)
  // The tile has a list of entities standing on it
  private val entList: mutable.Set[Entity] = mutable.Set()
  
  // Getter for the tile coordinates
  def getCoords: Tuple = (x,y)

  def getTopTile: Option[Tile] = top
  def getLeftTile: Option[Tile] = left
  def getBottomTile: Option[Tile] = bottom
  def getRightTile: Option[Tile] = right
  
  def getEntities: mutable.Set[Entity] = entList
  
  def updateTile(): Unit = {
    // This method must check if new entities have moved to the tile
    // and if adjacent tiles have changed
    // It seems a bit difficult, so I'll leave it unfinished for now
  }

  def receiveMove(action: Move): Unit =
    // assert that this.adjacentTiles.exists(_.contains(action.targetTile)) 
    // Add the entity to the entity list
    entList += action.entity

  def receiveMeteor(meteor: Meteor): Unit = {
    // Every entity standing on the tile receives the attack
    for (entity <- entList)
      entity.receiveMeteor(meteor)
  }
}