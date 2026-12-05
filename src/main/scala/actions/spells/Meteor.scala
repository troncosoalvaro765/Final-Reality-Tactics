package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.characters.MagicalCharacter
import cl.uchile.dcc.entities.{Enemy, Entity}
import cl.uchile.dcc.entities.characters.magical.BlackMage
import cl.uchile.dcc.items.weapons.MagicalWeapon
import cl.uchile.dcc.map.Tile

class Meteor(name: String, caster: BlackMage) extends ASpell(name, caster) {

  val manaCost: Double = 50

  override def castOn(target: Target): Unit = target.receiveMeteor(this)
}
