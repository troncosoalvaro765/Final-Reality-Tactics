package cl.uchile.dcc
package actions.itemActions

import actions.Action
import items.Item

trait ItemAction extends Action{
  var possibleItems: Set[Item] // Set with the names of the possible classes
  
  def getPossibleItems: Set[Item]
}
