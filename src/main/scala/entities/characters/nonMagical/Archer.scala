package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.Wand
import cl.uchile.dcc.map.Tile

class Archer (override val name: String,
              currentTile: Tile,
              override val maxHp: Int = 1) extends Character(name, currentTile, maxHp) {
  // Starting values of the class
  var defense: Double = 2.0
  var weight: Double = 3.0
  var weapon: Option[Weapon] = None

  allowedWeapons += classOf[Bow]
  allowedWeapons += classOf[Sword]
  allowedWeapons += classOf[Wand]

  override def equipSword(s: Sword): Unit = setWeapon(s)
  override def equipBow(b: Bow): Unit = setWeapon(b)
  override def equipWand(w: Wand): Unit = setWeapon(w)
}
