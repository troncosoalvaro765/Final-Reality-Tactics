package cl.uchile.dcc
package items

import cl.uchile.dcc.controller.actionSystem.ATarget

trait Item extends ATarget {
  val name: String
  def getName: String = name
}
