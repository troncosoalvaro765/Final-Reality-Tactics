package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.magical.{MagicalCharacter, WhiteMage}
import cl.uchile.dcc.items.weapons.{MagicalWeapon, Weapon}
import cl.uchile.dcc.map.Tile

class Heal(name: String, caster: WhiteMage) extends ASpell(name, caster) {
  
  val manaCost: Double = 15
  
  override def getCasterBonus: Double = 
    caster.getWeapon.map(_.getMagicDamage).getOrElse(0) / 4

  def validateTarget(target: Tile): Unit = ???
  // If target != Tile
  // throw InvalidSpellTargetException(this, target)
}
