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

  def performHeal(target: Character): Unit = execute(new Heal("Heal", this), target)

  def performPurify(target: Enemy): Unit = execute(new Purify("Purify", this), target)

  override def equipStaff(s: Staff): Unit = setWeapon(s)
  override def equipBow(b: Bow): Unit = setWeapon(b)
  override def equipWand(w: Wand): Unit = setWeapon(w)
}