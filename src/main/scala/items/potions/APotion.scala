package cl.uchile.dcc
package items.potions

import items.Item

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.entities.characters

abstract class APotion(val name: String) extends Potion {
  def getName: String = name
  
  // The baseline is doing nothing, since magical potions shouldn't affect normal characters 
  override def useOn(character: characters.Character): Unit = ()
}
