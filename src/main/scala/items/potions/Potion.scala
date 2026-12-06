package cl.uchile.dcc
package items.potions

import items.Item

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.{ItemAction, UsePotion}
import cl.uchile.dcc.entities.characters.Character

/** An item that a character consumes to get an effect.
 *
 * Common potions can be used by any character; magical potions only by magical ones.
 */
trait Potion extends Item {

  /** Applies the effect of the potion to the character.
   *
   * It does not remove the potion from the inventory: the character does that once the effect
   * has been applied without errors.
   *
   * @param character the character that consumes the potion.
   * @throws exceptions.InvalidPotionException if the character can't use this potion.
   */
  def useOn(character: Character): Unit
}
