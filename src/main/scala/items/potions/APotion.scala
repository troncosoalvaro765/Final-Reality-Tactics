package cl.uchile.dcc
package items.potions

import items.Item

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.entities.characters

/** Base class of the potions.
 *
 * By default a potion has no effect, so a potion only overrides [[useOn]] for what it does.
 *
 * @param name the name of the potion.
 */
abstract class APotion(val name: String) extends Potion {
  
  // The baseline is doing nothing, since magical potions shouldn't affect normal characters 
  override def useOn(character: characters.Character): Unit = ()
}
