package cl.uchile.dcc
package actions.itemActions

import items.Item

abstract class AbstractItemAction(val name: String, val item: Item) extends ItemAction
