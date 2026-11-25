package cl.uchile.dcc
package actions

import actions.actionSystem.{Source, Target}

trait Action {
  val name: String
  def execute(source: Source, target: Target): Unit = ()
}
