package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.MagicalCharacter
import cl.uchile.dcc.items.weapons.Weapon
import cl.uchile.dcc.map.Tile

/** A magical action cast by a [[entities.characters.magical.MagicalCharacter]].
 *
 * A spell chooses which `receive` method of the target applies to it, in [[castOn]].
 */
trait Spell extends Action {

  /** The mana points spent when the spell is cast successfully. */
  val manaCost: Double

  /** The mage that casts the spell. */
  def caster: MagicalCharacter

  /** The amount that depends on the caster, as the spell defines it.
   *
   * It is derived from the magic attack points of the caster's weapon, including the Magical
   * Strength boost. Each spell applies its own fraction of the magic damage.
   */
  def getCasterBonus: Double

  /** Delivers this spell to the receiving method of the target that matches its kind. */
  def castOn(target: Target): Unit
}
