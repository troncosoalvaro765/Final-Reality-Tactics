package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.magical.MagicalCharacter
import cl.uchile.dcc.items.weapons.Weapon
import cl.uchile.dcc.map.Tile

trait Spell extends Action {
  val manaCost: Double
  def caster: MagicalCharacter
  
  def getCasterBonus: Double

  /** Delivers this spell to the receiving method of the target that matches its kind. */
  def castOn(target: Target): Unit
}
