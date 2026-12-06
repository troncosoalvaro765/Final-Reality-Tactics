package cl.uchile.dcc
package exceptions

import actions.actionSystem.Source

case class InvalidActionException(source: Source)
  extends GameplayException(s"${source.name} can´t execute this action!")