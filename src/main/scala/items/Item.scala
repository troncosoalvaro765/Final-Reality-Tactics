package cl.uchile.dcc
package items

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.UsePotion

trait Item {
  val name: String
  def getName: String = name
}
