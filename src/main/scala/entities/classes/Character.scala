package cl.uchile.dcc
package entities.classes

import actions.Action
import actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import controller.actionSystem.Target
import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.items.potions.Potion

abstract class Character(override val name: String, currentTile: Tile) extends AEntity(name, currentTile) {
  var weapon: Weapon

  var actionBarMax: Double = weight + (0.5 * weapon.getWeight)
  var actionBar: Double = 0
  // All characters are able to get their weapon
  def getWeapon: Weapon = weapon

  // All characters are able to equip weapons
  possibleActions += classOf[EquipWeapon]

  // All characters have an inventory
  var inventory: Set[Item] = Set()

  // characters can use items
  def doAction(action: EquipWeapon, target: Target[Character]): Unit =
    action.executeOn(this)

  // Characters are able to perform itemActions
  def doAction(action: UsePotion, item: Potion): Unit = {
    // The action is sent to the item that defines what happens to the entity
    action.executeOn(this)

  def usePotion()
  }
}
