package cl.uchile.dcc
package exceptions

import entities.characters.Character

import cl.uchile.dcc.items.potions.Potion

/** A character tried to consume a potion it can't use, such as a magical potion for a
 * non-magical character. The potion stays in the inventory.
 *
 * @param character the character that tried to use it.
 * @param potion    the rejected potion.
 */
case class InvalidPotionException(character: Character, potion: Potion)
  extends GameplayException(s"${character.name} can't use ${potion.name}")
