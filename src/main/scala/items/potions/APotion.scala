package cl.uchile.dcc
package items.potions

import items.Item

abstract class APotion(private val name: String) extends Item {
  override def getName: String = super.getName
}
