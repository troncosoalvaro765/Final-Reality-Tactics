package cl.uchile.dcc
package TestDoubles

import actions.Action
import actions.actionSystem.Source

import scala.collection.mutable

// PlainSource is a minimal Source whose allowed actions you choose in the constructor and which 
// overrides none of the performX methods. It lets ActionSystemTest check 
// Source.execute (the allowed-action check and the default InvalidActionException) without involving a real entity.

/** A source that can perform the given classes of action but does nothing special with them. */
class PlainSource(val name: String, allowed: Class[_ <: Action]*) extends Source {
  def getPossibleActions: mutable.Set[Class[_ <: Action]] = mutable.Set(allowed*)
}
