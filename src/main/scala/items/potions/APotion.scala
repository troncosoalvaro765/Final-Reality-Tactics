package cl.uchile.dcc
package items.potions

import items.Item

import cl.uchile.dcc.actions.Action

abstract class APotion(val name: String) extends Item {
  
  def getName: String = name

}
