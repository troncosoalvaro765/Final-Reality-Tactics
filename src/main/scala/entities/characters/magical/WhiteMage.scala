package cl.uchile.dcc
package entities.characters.magical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.{Heal, Purify, Spell}
import cl.uchile.dcc.entities.Enemy
import cl.uchile.dcc.entities.characters.{Character, MagicalCharacter}
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}
import cl.uchile.dcc.map.Tile

/** A mage with 2 defense and 2 weight that casts white magic ([[actions.spells.Heal]] and
 * [[actions.spells.Purify]]) and can equip bows, wands and staffs.
 *
 * @param name        the name of the mage.
 * @param currentTile the tile where it starts.
 * @param maxHp       the maximum health points.
 * @param maxMana     the maximum mana points.
 */
class WhiteMage (name: String,
                 currentTile: Tile,
                 maxHp: Int = 1,
                 maxMana: Int) 
  extends MagicalCharacter(name, currentTile, maxHp, maxMana, defense = 2.0, weight = 2.0) {

  allowedWeapons += classOf[Bow]
  allowedWeapons += classOf[Wand]
  allowedWeapons += classOf[Staff]

  possibleActions += classOf[Heal]
  possibleActions += classOf[Purify]

  /** Casts Heal on a character.
   *
   * @param target the character healed.
   */
  def performHeal(target: Character): Unit = execute(new Heal("Heal", this), target)

  /** Casts Purify on an enemy.
   *
   * @param target the enemy cursed.
   */
  def performPurify(target: Enemy): Unit = execute(new Purify("Purify", this), target)

  override def equipStaff(s: Staff): Unit = setWeapon(s)
  override def equipBow(b: Bow): Unit = setWeapon(b)
  override def equipWand(w: Wand): Unit = setWeapon(w)
}