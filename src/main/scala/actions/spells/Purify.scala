package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.entities.{Enemy, Entity}
import cl.uchile.dcc.entities.characters.magical.{MagicalCharacter, WhiteMage}
import cl.uchile.dcc.items.weapons.{MagicalWeapon, Weapon}
import cl.uchile.dcc.map.Tile

class Purify(name: String, caster: WhiteMage) extends ASpell(name, caster) {

  val manaCost: Double = 25

  override def getCasterBonus: Double =
    caster.getWeapon.map(_.getMagicDamage).getOrElse(0) / 2

  def validateTarget(target: Enemy): Unit = ???
  // If target != Enemy
  // throw InvalidSpellTargetException(this, target)
}
