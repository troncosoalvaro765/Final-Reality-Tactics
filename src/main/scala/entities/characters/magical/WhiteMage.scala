package cl.uchile.dcc
package entities.characters.magical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.{Heal, Purify, Spell}
import cl.uchile.dcc.entities.Enemy
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}
import cl.uchile.dcc.map.Tile

class WhiteMage (override val name: String,
                 currentTile: Tile,
                 override val maxHp: Int = 1,
                 maxMana: Int = 50) extends MagicalCharacter(name, currentTile, maxHp, maxMana) {
  // Starting values of the class
  var defense: Double = 2.0
  var weight: Double = 2.0
  var weapon: Option[Weapon] = None

  allowedWeapons += classOf[Bow]
  allowedWeapons += classOf[Wand]
  allowedWeapons += classOf[Staff]

  def performHeal(target: Character): Unit = {
    val heal: Heal = new Heal("Heal", this)
    target.receiveHeal(heal)
    this.setMana(heal.manaCost)
  }

  def performPurify(target: Enemy): Unit = {
    val purify: Purify = new Purify("Purify", this)
    target.receivePurify(purify)
    this.setMana(purify.manaCost)
  }

  override def equipStaff(s: Staff): Unit = setWeapon(s)
  override def equipBow(b: Bow): Unit = setWeapon(b)
  override def equipWand(w: Wand): Unit = setWeapon(w)
}