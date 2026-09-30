package cl.uchile.dcc
package items.potions

import items.Item

abstract class APotion extends Item {
  override def getName: String = name
}
