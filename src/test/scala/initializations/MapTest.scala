package cl.uchile.dcc
package inicializations

import map.{Map, Tile}

import entities.Entity
import munit.FunSuite

class MapTest extends FunSuite {
  var map: Map = _
  var tile0: Tile = _
  var tile1: Tile = _
  var tile2: Tile = _
  var tile3: Tile = _
  var tile4: Tile = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = new Map
    tile0 = new Tile(0,0)
    tile1 = new Tile(1,0)
    tile2 = new Tile(0,1)
    tile3 = new Tile(-1,0)
    tile4 = new Tile(0,-1)
    map.addTile(tile0)
    map.addTile(tile1)
    map.addTile(tile2)
    map.addTile(tile3)
    map.addTile(tile4)
  }

  test("A tile has x,y coordinates") {
    assertEquals(tile0.getCoords, (0,0))
  }

  test("A tile has a set of Units"){
    assert(tile0.getEntities.isInstanceOf[Set[Entity]])
  }

  test("The map has a set of tiles") {
    assert(map.getTiles.isInstanceOf[Set[Tile]])
  }
  
  test("A tile knows what its adjacent tiles are"){
    // This one is a bit complicated so ill leave it for later
    assertEquals(tile0.right, Some(tile1))
    assertEquals(tile0.top, Some(tile2))
    assertEquals(tile0.left, Some(tile3))
    assertEquals(tile0.bottom, Some(tile4))
  }
}