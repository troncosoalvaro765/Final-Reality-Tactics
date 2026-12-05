package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.map.Tile

class Knight (override val name: String, 
              currentTile: Tile, 
              override val maxHp: Int = 1) extends Character(name, currentTile, maxHp, defense = 4.0, weight = 5.0) {

  allowedWeapons += classOf[Sword]
  allowedWeapons += classOf[Dagger]
  allowedWeapons += classOf[Bow]

  override def equipSword(s: Sword): Unit = setWeapon(s)
  override def equipDagger(d: Dagger): Unit = setWeapon(d)
  override def equipBow(b: Bow): Unit = setWeapon(b)
}
