package cl.uchile.dcc
package entities.classes.nonMagical

import actions.itemActions.EquipWeapon
import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.controller.actionSystem.Target

abstract class ACharacter(override val name: String, currentTile: Tile) extends AEntity(name, currentTile) {
  var weapon: Weapon

  var actionBarMax: Double = weight + (0.5 * weapon.getWeight)
  var actionBar: Double = 0
  // All characters are able to get their weapon
  def getWeapon: Weapon = weapon

  // All characters are able to equip weapons
  possibleActions += classOf[EquipWeapon]

  // All characters have an inventory
  var inventory: Set[Item] = Set()

  override def doAction(action: Action, target: Target): Unit = ???
}
