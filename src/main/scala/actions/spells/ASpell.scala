package cl.uchile.dcc
package actions.spells

import entities.characters.magical.MagicalCharacter

import cl.uchile.dcc.items.weapons.Weapon

abstract class ASpell(val name: String, val caster: MagicalCharacter) extends Spell {

  def getCasterBonus: Double =
    caster.getWeapon.map(_.getMagicDamage).getOrElse(0)
}
