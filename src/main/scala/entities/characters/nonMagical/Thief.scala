package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.Wand
import cl.uchile.dcc.map.Tile

/** A character with 3 defense and 2 weight that can equip daggers and swords. */
class Thief (override val name: String,
             currentTile: Tile,
             override val maxHp: Int = 1) extends Character(name, currentTile, maxHp, defense = 3.0, weight = 2.0) {

  allowedWeapons += classOf[Dagger]
  allowedWeapons += classOf[Sword]

  override def equipSword(s: Sword): Unit = setWeapon(s)
  override def equipDagger(d: Dagger): Unit = setWeapon(d)
}
