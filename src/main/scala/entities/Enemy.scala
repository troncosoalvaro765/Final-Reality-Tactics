package cl.uchile.dcc
package entities

import classes.EntityClass
import items.Item

import cl.uchile.dcc.items.weapons.Weapon

class Enemy(val name: String, val eclass: EntityClass) extends AEntity {
  // Asumo que los enemigos también tienen clases
  // Aquí irán métodos supongo, por ahora no tiene nada más

  var weapon: Weapon = eclass.getWeapon

  var hp: Int = eclass.getHp
  var defense: Int = eclass.getDefense
  var weight: Double = eclass.getWeight

  var actionBarMax: Double = weight
  var actionBar: Double = 0
}