package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.Wand
import cl.uchile.dcc.map.Tile

class Thief (override val name: String,
             currentTile: Tile,
             override val maxHp: Int = 1) extends Character(name, currentTile, maxHp) {
  // Starting values for the class
  var defense: Double = 3.0
  var weight: Double = 2.0
  var weapon: Option[Weapon] = None

  allowedWeapons += classOf[Dagger]
  allowedWeapons += classOf[Sword]

  override def equipSword(s: Sword): Unit = setWeapon(s)
  override def equipDagger(d: Dagger): Unit = setWeapon(d)
}
