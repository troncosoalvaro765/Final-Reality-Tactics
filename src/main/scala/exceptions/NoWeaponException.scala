package cl.uchile.dcc
package exceptions

import entities.characters.Character

case class NoWeaponException(character: Character)
  extends GameplayException(s"${character.name} doesn't have a weapon!")