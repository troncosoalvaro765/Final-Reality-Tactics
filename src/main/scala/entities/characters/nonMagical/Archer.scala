package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.Wand
import cl.uchile.dcc.map.Tile

/** A character with 2 defense and 3 weight that can equip bows, swords and wands. */
class Archer (override val name: String,
              currentTile: Tile,
              override val maxHp: Int = 1) extends Character(name, currentTile, maxHp, defense = 2.0, weight = 3.0) {

  allowedWeapons += classOf[Bow]
  allowedWeapons += classOf[Sword]
  allowedWeapons += classOf[Wand]

  override def equipSword(s: Sword): Unit = setWeapon(s)
  override def equipBow(b: Bow): Unit = setWeapon(b)
  override def equipWand(w: Wand): Unit = setWeapon(w)
}
