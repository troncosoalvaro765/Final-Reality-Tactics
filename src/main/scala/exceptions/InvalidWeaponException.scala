package cl.uchile.dcc
package exceptions

import entities.characters.Character
import items.weapons.Weapon

case class InvalidWeaponException(character: Character, weapon: Weapon)
  extends GameplayException(s"${character.name} can't equip ${weapon.name}")