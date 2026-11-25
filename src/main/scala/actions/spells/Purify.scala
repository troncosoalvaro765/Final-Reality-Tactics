package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.map.Tile

class Purify(name: String, manaCost: Double) extends Spell(name, manaCost) {

  override def castOn(entity: Entity): Unit = ???

  def validateTarget(target: Entity): Unit = ???
  // If target != Enemy
  // throw InvalidSpellTargetException(this, target)
}
