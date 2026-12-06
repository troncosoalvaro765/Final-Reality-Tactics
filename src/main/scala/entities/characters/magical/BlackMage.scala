package cl.uchile.dcc
package entities.characters.magical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.{Meteor, Spell, Thunder}
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.MagicalCharacter
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger}
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}
import cl.uchile.dcc.map.Tile

/** A mage with 3 defense and 3 weight that casts black magic ([[actions.spells.Thunder]] and
 * [[actions.spells.Meteor]]) and can equip daggers, wands and staffs.
 *
 * @param name        the name of the mage.
 * @param currentTile the tile where it starts.
 * @param maxHp       the maximum health points.
 * @param maxMana     the maximum mana points.
 */
class BlackMage (name: String,
                 currentTile: Tile,
                 maxHp: Int = 1,
                 maxMana: Int)
  extends MagicalCharacter(name, currentTile, maxHp, maxMana,  defense = 3.0, weight = 3.0) {
  
  allowedWeapons += classOf[Dagger]
  allowedWeapons += classOf[Wand]
  allowedWeapons += classOf[Staff]

  possibleActions += classOf[Thunder]
  possibleActions += classOf[Meteor]

  /** Casts Thunder on an entity.
   *
   * @param target the entity struck by the spell.
   */
  def performThunder(target: Entity): Unit = execute(new Thunder("Thunder", this), target)

  /** Casts Meteor on a tile, hitting every entity that stands on it.
   *
   * @param target the tile hit by the spell.
   */
  def performMeteor(target: Tile): Unit = execute(new Meteor("Meteor", this), target)

  override def equipDagger(d: Dagger): Unit = setWeapon(d)
  override def equipStaff(s: Staff): Unit = setWeapon(s)
  override def equipWand(w: Wand): Unit = setWeapon(w)
}
