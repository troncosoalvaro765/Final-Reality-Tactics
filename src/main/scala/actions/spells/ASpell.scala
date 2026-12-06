package cl.uchile.dcc
package actions.spells

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.characters.MagicalCharacter
import cl.uchile.dcc.items.weapons.Weapon

/** Base class of the spells.
 *
 * @param name   the name of the spell.
 * @param caster the mage that casts it.
 */
abstract class ASpell(val name: String, val caster: MagicalCharacter) extends Spell {

  /** Magic attack points of the caster's equipped weapon (0 if it has none). */
  protected def magicDamage: Double =
    caster.getWeapon.map(_.getMagicDamage).getOrElse(0) * caster.getSpellMultiplier

  def getCasterBonus: Double = magicDamage

  override def execute(source: Source, target: Target): Unit =
    source.performSpell(this, target)
}
