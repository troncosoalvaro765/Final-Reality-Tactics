package cl.uchile.dcc
package map

import entities.Entity

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.actionSystem.Targets.MoveTarget
import cl.uchile.dcc.actions.spells.{Meteor, Spell}
import cl.uchile.dcc.actions.standardActions.Move

import scala.collection.mutable

/** A square of the map where units can stand.
 *
 * A tile knows its coordinates, its adjacent tiles and the entities standing on it.
 *
 * @param x the horizontal coordinate.
 * @param y the vertical coordinate.
 */
class Tile(val x: Int, val y: Int) extends MoveTarget { // The tile is initialized with coordinates 
  // The coordinates correspond to the tile's bottom-left corner (Assuming they are a square)
  
  // For now tiles save their adjacent tiles, but maybe ill just get them from map
  var top: Option[Tile] = None
  var left: Option[Tile] = None
  var bottom: Option[Tile] = None
  var right: Option[Tile] = None
  private val adjacentTiles: mutable.Set[Tile] = mutable.Set()

  /** The tiles a entity standing here could move to. */
  def getAdjacentTiles: Set[Tile] = adjacentTiles.toSet

  // The tile has a list of entities standing on it
  private val entList: mutable.Set[Entity] = mutable.Set()

  /** The coordinates of the tile. */
  def getCoords: (Int, Int) = (x,y)

  /** Getters for every adjacent tile */
  def getTopTile: Option[Tile] = top
  def getLeftTile: Option[Tile] = left
  def getBottomTile: Option[Tile] = bottom
  def getRightTile: Option[Tile] = right

  /** The entities currently standing on this tile */
  def getEntities: mutable.Set[Entity] = entList

  /** Links this tile with another one, in both directions. Only the map builds the grid. */
  def connect(other: Tile): Unit = {
    adjacentTiles += other
    other.adjacentTiles += this
  }

  /** Registers an entity as standing here. Only entities call this, when they are placed or moved. */
  def addEntity(entity: Entity): Unit =
    entList += entity

  /** Unregisters an entity from this tile. Only entities call this, when they move away. */
  def removeEntity(entity: Entity): Unit =
    entList -= entity

  /** True if an entity standing here could move to the other tile. */
  def isAdjacentTo(other: Tile): Boolean = adjacentTiles.contains(other)

  /** Moves the entity of the action onto this tile.
   *
   * @throws exceptions.InvalidMoveException if this tile is not adjacent to the entity's tile.
   * @throws exceptions.NoHealthException if the entity is knocked out.
   */
  override def receiveMove(action: Move): Unit =
    action.entity.moveTo(this)

  /** Receives a meteor that hits every entity standing on this tile
   *
   * @param meteor spell cast onto this tile
   */
  override def receiveMeteor(meteor: Meteor): Unit = {
    // Every entity standing on the tile receives the attack
    for (entity <- entList.toList)
      entity.receiveMeteor(meteor)
  }
}