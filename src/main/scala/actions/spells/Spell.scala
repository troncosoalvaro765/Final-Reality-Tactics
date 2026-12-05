package cl.uchile.dcc
package actions.spells

import actions.Action

import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.characters.magical.MagicalCharacter
import cl.uchile.dcc.items.weapons.Weapon
import cl.uchile.dcc.map.Tile

trait Spell extends Action {
  val manaCost: Double
  
  def getCasterBonus: Double
}
