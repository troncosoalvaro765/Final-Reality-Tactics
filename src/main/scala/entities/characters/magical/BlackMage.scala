package cl.uchile.dcc
package entities.characters.magical

import items.Item
import items.weapons.Weapon

import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.{Meteor, Spell, Thunder}
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger}
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}
import cl.uchile.dcc.map.Tile

class BlackMage (override val name: String,
                 currentTile: Tile,
                 override val maxHp: Int = 1,
                 maxMana: Int = 50) extends MagicalCharacter(name, currentTile, maxHp, maxMana) {
  // Starting values of the class
  var defense: Double = 3.0
  var weight: Double = 3.0
  var weapon: Option[Weapon] = None

  allowedWeapons += classOf[Dagger]
  allowedWeapons += classOf[Wand]
  allowedWeapons += classOf[Staff]

  possibleActions += classOf[Thunder]
  possibleActions += classOf[Meteor]

  def performThunder(target: Entity): Unit = execute(new Thunder("Thunder", this), target)

  def performMeteor(target: Tile): Unit = execute(new Meteor("Meteor", this), target)

  override def equipDagger(d: Dagger): Unit = setWeapon(d)
  override def equipStaff(s: Staff): Unit = setWeapon(s)
  override def equipWand(w: Wand): Unit = setWeapon(w)
}
