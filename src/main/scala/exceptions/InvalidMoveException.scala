package cl.uchile.dcc
package exceptions

import map.Tile
import exceptions.GameplayException

case class InvalidMoveException(from: Tile, to: Tile)
  extends GameplayException(s"Invalid move: the target tile is not adjacent")