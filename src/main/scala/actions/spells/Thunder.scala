package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.magical.BlackMage
import cl.uchile.dcc.items.weapons.MagicalWeapon
import cl.uchile.dcc.map.Tile

class Thunder(name: String, caster: BlackMage) extends ASpell(name, caster) {

  val manaCost: Double = 20

  def validateTarget(target: Tile): Unit = ???
  // If target != Tile
  // throw InvalidSpellTargetException(this, target)
}
