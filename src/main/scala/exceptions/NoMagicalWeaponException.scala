package cl.uchile.dcc
package exceptions

import entities.characters.MagicalCharacter

case class NoMagicalWeaponException(character: MagicalCharacter)
  extends GameplayException(s"${character.name} needs a MagicalWeapon in order to cast spells")