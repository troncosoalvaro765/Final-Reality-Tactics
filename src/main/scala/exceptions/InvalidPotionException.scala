package cl.uchile.dcc
package exceptions

import entities.characters.Character

import cl.uchile.dcc.items.potions.Potion

case class InvalidPotionException(character: Character, potion: Potion)
  extends GameplayException(s"${character.name} can't use ${potion.name}")
