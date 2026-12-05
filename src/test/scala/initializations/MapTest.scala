package cl.uchile.dcc
package initializations

import actions.standardActions.Move
import exceptions.InvalidMoveException
import map.{GameMap, Tile}
import cl.uchile.dcc.TestSetup

import munit.FunSuite

class MapTest extends FunSuite with TestSetup {

  var map: GameMap = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
  }

  /** Coordinates of the neighbours of the tile at (x, y). */
  private def neighbourCoords(x: Int, y: Int): Set[(Int, Int)] =
    map.getTile(x, y).get.getAdjacentTiles.map(_.getCoords)

  // Tile

  test("A tile has x, y coordinates") {
    val tile = new Tile(4, 7)
    assertEquals(tile.x, 4)
    assertEquals(tile.y, 7)
    assertEquals(tile.getCoords, (4, 7))
  }

  test("A new tile has no units and no adjacent tiles") {
    val tile = new Tile(1, 1)
    assert(tile.getEntities.isEmpty)
    assert(tile.getAdjacentTiles.isEmpty)
  }

  test("Connecting two tiles makes them adjacent in both directions") {
    val a = new Tile(1, 1)
    val b = new Tile(2, 1)
    a.connect(b)
    assert(a.isAdjacentTo(b))
    assert(b.isAdjacentTo(a))
    assertEquals(a.getAdjacentTiles, Set(b))
    assertEquals(b.getAdjacentTiles, Set(a))
  }

  test("Connecting the same tiles twice does not duplicate the adjacency") {
    val a = new Tile(1, 1)
    val b = new Tile(2, 1)
    a.connect(b)
    a.connect(b)
    assertEquals(a.getAdjacentTiles.size, 1)
  }

  test("Tiles that were not connected are not adjacent") {
    val a = new Tile(1, 1)
    val b = new Tile(2, 1)
    assert(!a.isAdjacentTo(b))
  }

  test("A tile is not adjacent to itself") {
    val tile = map.getTile(2, 2).get
    assert(!tile.isAdjacentTo(tile))
  }

  test("A tile can register and unregister units") {
    val tile = map.getTile(1, 1).get
    val enemy = enemyAt(map.getTile(2, 2).get)
    tile.addEntity(enemy)
    assert(tile.getEntities.contains(enemy))
    tile.removeEntity(enemy)
    assert(!tile.getEntities.contains(enemy))
  }

  test("Registering the same unit twice keeps a single entry") {
    val tile = map.getTile(1, 1).get
    val enemy = enemyAt(tile)
    tile.addEntity(enemy)
    assertEquals(tile.getEntities.size, 1)
  }

  test("Unregistering a unit that is not on the tile changes nothing") {
    val tile = map.getTile(1, 1).get
    val enemy = enemyAt(map.getTile(3, 3).get)
    tile.removeEntity(enemy)
    assert(tile.getEntities.isEmpty)
  }

  test("A unit is registered on its starting tile when it is created") {
    val tile = map.getTile(2, 2).get
    val knight = knightAt(tile)
    assertEquals(tile.getEntities.toSet, Set[entities.Entity](knight))
  }

  test("A tile can hold several units") {
    val tile = map.getTile(2, 2).get
    val knight = knightAt(tile)
    val enemy = enemyAt(tile)
    assertEquals(tile.getEntities.toSet, Set[entities.Entity](knight, enemy))
  }

  test("Receiving a Move action moves the unit to this adjacent tile") {
    val from = map.getTile(1, 1).get
    val to = map.getTile(2, 1).get
    val knight = knightAt(from)
    to.receiveMove(new Move("Move", knight))
    assertEquals(knight.getCurrentTile, to)
    assert(to.getEntities.contains(knight))
    assert(!from.getEntities.contains(knight))
  }

  test("Receiving a Move action from a non-adjacent tile throws and changes nothing") {
    val from = map.getTile(1, 1).get
    val far = map.getTile(3, 3).get
    val knight = knightAt(from)
    intercept[InvalidMoveException] {
      far.receiveMove(new Move("Move", knight))
    }
    assertEquals(knight.getCurrentTile, from)
    assert(from.getEntities.contains(knight))
    assert(far.getEntities.isEmpty)
  }

  test("A diagonal tile is not adjacent") {
    val from = map.getTile(1, 1).get
    val diagonal = map.getTile(2, 2).get
    assert(!from.isAdjacentTo(diagonal))
  }

  // ---------- GameMap ----------

  test("The map has width * height tiles") {
    assertEquals(map.getTiles.size, 9)
    assertEquals(newMap(4, 2).getTiles.size, 8)
  }

  test("The map keeps its dimensions") {
    val rect = newMap(4, 2)
    assertEquals(rect.width, 4)
    assertEquals(rect.height, 2)
  }

  test("Coordinates start at (1, 1) and every tile is distinct") {
    val coords = map.getTiles.map(_.getCoords)
    assertEquals(coords.toSet.size, 9)
    assertEquals(coords.toSet, (for (x <- 1 to 3; y <- 1 to 3) yield (x, y)).toSet)
  }

  test("getTile returns the tile with the given coordinates") {
    assertEquals(map.getTile(1, 1).map(_.getCoords), Some((1, 1)))
    assertEquals(map.getTile(3, 2).map(_.getCoords), Some((3, 2)))
    assertEquals(map.getTile(3, 3).map(_.getCoords), Some((3, 3)))
  }

  test("getTile returns None for coordinates outside the map") {
    assertEquals(map.getTile(0, 1), None)
    assertEquals(map.getTile(1, 0), None)
    assertEquals(map.getTile(4, 1), None)
    assertEquals(map.getTile(1, 4), None)
    assertEquals(map.getTile(-1, -1), None)
  }

  test("A corner tile has exactly two neighbours") {
    assertEquals(neighbourCoords(1, 1), Set((2, 1), (1, 2)))
    assertEquals(neighbourCoords(3, 3), Set((2, 3), (3, 2)))
    assertEquals(neighbourCoords(1, 3), Set((2, 3), (1, 2)))
    assertEquals(neighbourCoords(3, 1), Set((2, 1), (3, 2)))
  }

  test("An edge tile has exactly three neighbours") {
    assertEquals(neighbourCoords(2, 1), Set((1, 1), (3, 1), (2, 2)))
    assertEquals(neighbourCoords(1, 2), Set((1, 1), (1, 3), (2, 2)))
  }

  test("An interior tile has exactly four neighbours") {
    assertEquals(neighbourCoords(2, 2), Set((1, 2), (3, 2), (2, 1), (2, 3)))
  }

  test("Adjacency is symmetric across the whole map") {
    for (tile <- map.getTiles; neighbour <- tile.getAdjacentTiles)
      assert(neighbour.isAdjacentTo(tile))
  }

  test("A 1x1 map has a single tile with no neighbours") {
    val single = newMap(1, 1)
    assertEquals(single.getTiles.size, 1)
    assert(single.getTile(1, 1).get.getAdjacentTiles.isEmpty)
  }

  test("In a 1xN map the end tiles have one neighbour and the others two") {
    val line = newMap(1, 4)
    assertEquals(line.getTile(1, 1).get.getAdjacentTiles.size, 1)
    assertEquals(line.getTile(1, 2).get.getAdjacentTiles.size, 2)
    assertEquals(line.getTile(1, 3).get.getAdjacentTiles.size, 2)
    assertEquals(line.getTile(1, 4).get.getAdjacentTiles.size, 1)
  }
}