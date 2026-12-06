package cl.uchile.dcc
package exceptions

import map.Tile
import exceptions.GameplayException

/** The destination of a move is not adjacent to the current tile.
 *
 * @param from the tile where the entity stands.
 * @param to   the requested destination.
 */
case class InvalidMoveException(from: Tile, to: Tile)
  extends GameplayException(s"Invalid move: the target tile is not adjacent")