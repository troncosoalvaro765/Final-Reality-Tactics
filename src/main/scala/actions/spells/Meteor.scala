package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.magical.BlackMage
import cl.uchile.dcc.map.Tile

class Meteor(name: String, manaCost: Double) extends Spell(name, manaCost) {

  override def castOn(entity: Entity): Unit = ???
  override def castOn(tile: Tile): Unit = ???

  // Can only be executed by a BlackMage
  def execute(source: BlackMage, target: Target): Unit =
    source.performMeteor(this, target)
}
