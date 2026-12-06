package cl.uchile.dcc
package exceptions

import entities.characters.Character

/** A character tried to attack without an equipped weapon.
 *
 * @param character the unarmed character.
 */
case class NoWeaponException(character: Character)
  extends GameplayException(s"${character.name} doesn't have a weapon!")