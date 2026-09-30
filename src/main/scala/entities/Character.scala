package cl.uchile.dcc
package entities

import classes.{AEntityClass, EntityClass}
import items.Item

import cl.uchile.dcc.items.weapons.Weapon

class Character(val name: String, val eclass: EntityClass) extends AEntity {
  // Todos los personajes comparten tener un slot de arma y un inventario con 
  // objetos de tipo "Utilizable"
  var weapon: Weapon = eclass.getWeapon
  var inventory: Set[Item] = Set()

  var hp: Int = eclass.getHp
  var defense: Int = eclass.getDefense
  var weight: Double = eclass.getWeight
  
  var actionBarMax: Double = weight + (0.5 * weapon.getWeight)
  var actionBar: Double = 0
}
