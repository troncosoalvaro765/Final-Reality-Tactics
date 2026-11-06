package cl.uchile.dcc

import entities.{ACharacter, AEntity}
import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.map.Tile

abstract class MagicalCharacter(override val name: String, currentTile: Tile) extends ACharacter(name, currentTile) {
  // Todos los personajes comparten tener un slot de arma y un inventario con 
  // objetos de tipo "Utilizable"
  var mana: Int
}
