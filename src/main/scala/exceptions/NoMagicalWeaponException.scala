package cl.uchile.dcc
package exceptions

import entities.characters.MagicalCharacter

/** A mage tried to cast a spell without a magical weapon equipped.
 *
 * @param character the mage that needs one.
 */
case class NoMagicalWeaponException(character: MagicalCharacter)
  extends GameplayException(s"${character.name} needs a MagicalWeapon in order to cast spells")