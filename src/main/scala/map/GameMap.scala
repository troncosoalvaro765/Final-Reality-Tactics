package cl.uchile.dcc
package map

import entities.Entity

import scala.collection.mutable

// Renamed to GameMap so it doesn't clash with scala's native maps
/** A rectangular grid of tiles.
 *
 * Coordinates start at (1, 1). Each tile is linked to its horizontal and vertical neighbors,
 * so tiles in a corner have two neighbors, tiles on an edge have three, and the rest four.
 *
 * @param width  the number of columns, must be positive.
 * @param height the number of rows, must be positive.
 */
class GameMap(val width: Int, val height: Int) {

  private val grid: Vector[Vector[Tile]] =
    Vector.tabulate(width, height)((x, y) => new Tile(x + 1, y + 1))

  for (x <- 0 until width; y <- 0 until height) {
    if (x + 1 < width) grid(x)(y).connect(grid(x + 1)(y))
    if (y + 1 < height) grid(x)(y).connect(grid(x)(y + 1))
  }

  /** All the tiles of the map. */
  def getTiles: Seq[Tile] = grid.flatten

  /** The tile with the given coordinates.
   *
   * @param x the column, from 1 to `width`.
   * @param y the row, from 1 to `height`.
   * @return the tile, or None if the coordinates are outside the map.
   */
  def getTile(x: Int, y: Int): Option[Tile] =
    if (x >= 1 && x <= width && y >= 1 && y <= height) Some(grid(x - 1)(y - 1)) else None
}