package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.magical.BlackMage
import cl.uchile.dcc.items.weapons.MagicalWeapon
import cl.uchile.dcc.map.Tile

/** Black magic: reduces the health of the target entity by the magic damage. Costs 20 mana.
 *
 * @param name   the name of the spell.
 * @param caster the black mage that casts it.
 */
class Thunder(name: String, caster: BlackMage) extends ASpell(name, caster) {

  val manaCost: Double = 20

  override def castOn(target: Target): Unit = target.receiveThunder(this)
}
