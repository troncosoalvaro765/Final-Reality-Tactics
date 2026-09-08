package cl.uchile.dcc
package actions

import items.Item

trait ItemAction extends Action{
  var possibleItems: Set[String] // Set with the names of the possible classes
}
