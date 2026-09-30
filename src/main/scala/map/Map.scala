package cl.uchile.dcc
package map

import entities.Entity

import scala.collection.mutable

class Map {
  private var tileList: Set[Tile] = Set()

  // The following methods are a getter and a setters, and I don't really know how to implement
  // them properly yet, but the structure is there I guess
  
  def getTiles: Set[Tile] = tileList
  
  def addTile(tile: Tile): Unit = {
    tileList = tileList + tile
  }
}