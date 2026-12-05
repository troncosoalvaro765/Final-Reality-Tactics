package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.entities.characters.MagicalCharacter
import cl.uchile.dcc.entities.{Enemy, Entity}
import cl.uchile.dcc.entities.characters.magical.WhiteMage
import cl.uchile.dcc.items.weapons.{MagicalWeapon, Weapon}
import cl.uchile.dcc.map.Tile

class Purify(name: String, caster: WhiteMage) extends ASpell(name, caster) {

  val manaCost: Double = 25

  override def getCasterBonus: Double = magicDamage / 2

  override def castOn(target: Target): Unit = target.receivePurify(this)
}
