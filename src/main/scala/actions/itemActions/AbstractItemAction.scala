package cl.uchile.dcc
package actions.itemActions

import items.Item

abstract class AbstractItemAction(val name: String, val item: Item) extends ItemAction{
  // Every ItemAction shares the getter getPossibleItems, so I made this abstractClass to define it
  def getPossibleItems: Set[Item] = possibleItems
}
