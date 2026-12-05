package cl.uchile.dcc
package entities.characters.nonMagical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.map.Tile

class Knight (override val name: String, 
              currentTile: Tile, 
              override val maxHp: Int = 1) extends Character(name, currentTile, maxHp) {
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían valiar)
  var defense: Double = 4.0
  var weight: Double = 5.0
  var weapon: Option[Weapon] = None

  allowedWeapons += classOf[Sword]
  allowedWeapons += classOf[Dagger]
  allowedWeapons += classOf[Bow]

  override def equipSword(s: Sword): Unit = setWeapon(s)
  override def equipDagger(d: Dagger): Unit = setWeapon(d)
  override def equipBow(b: Bow): Unit = setWeapon(b)
}
