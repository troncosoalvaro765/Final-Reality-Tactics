package cl.uchile.dcc
package actions.itemActions

import items.Item

abstract class AbstractItemAction extends ItemAction{
  // Every ItemAction shares the getter getPossibleItems, so I made this abstractClass to define it
  def getPossibleItems: Set[Item] = possibleItems
}
