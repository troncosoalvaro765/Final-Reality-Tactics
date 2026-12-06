package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.MagicalCharacter
import cl.uchile.dcc.entities.characters.magical.WhiteMage
import cl.uchile.dcc.items.weapons.{MagicalWeapon, Weapon}
import cl.uchile.dcc.map.Tile

/** White magic: heals the target character by 20% of its maximum health plus a quarter of the
 * magic damage. Costs 15 mana.
 *
 * @param name   the name of the spell.
 * @param caster the white mage that casts it.
 */
class Heal(name: String, caster: WhiteMage) extends ASpell(name, caster) {
  
  val manaCost: Double = 15
  
  override def getCasterBonus: Double = magicDamage/ 4

  override def castOn(target: Target): Unit = target.receiveHeal(this)
}
