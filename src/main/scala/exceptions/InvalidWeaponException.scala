package cl.uchile.dcc
package exceptions

import entities.characters.Character
import items.weapons.Weapon

/** A character tried to equip a weapon its class can't use (Table 1 of the statement).
 *
 * @param character the character that tried to equip it.
 * @param weapon    the rejected weapon.
 */
case class InvalidWeaponException(character: Character, weapon: Weapon)
  extends GameplayException(s"${character.name} can't equip ${weapon.name}")