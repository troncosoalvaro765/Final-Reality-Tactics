package cl.uchile.dcc
package entities.classes

import actions.Action
import actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.actions.actionSystem.Targets.PotionTarget
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.items.potions.Potion

abstract class Character(override val name: String, currentTile: Tile, val maxHp: Int = 1) extends AEntity(name, currentTile) with PotionTarget{
  // Characters can also receive the effects of potions

  var weapon: Weapon

  var actionBarMax: Double = weight + (0.5 * weapon.getWeight)
  var actionBar: Double = 0
  
  // Getters
  def getWeapon: Weapon = weapon
  def getMaxHp: Int = maxHp

  // All characters are able to equip weapons
  possibleActions += classOf[EquipWeapon]

  // All characters have an inventory
  var inventory: Set[Item] = Set()

  // characters can use items
  override def performEquip(equip: EquipWeapon, target: Target): Unit =
    target.receiveEquip(equip)

  // Characters are able to perform itemActions
  override def performPotion(potion: UsePotion, target: Target): Unit =
    target.receivePotion(potion)

  override def receivePotion(action: UsePotion): Unit =
    action.potion.useOn(this) // Depends on the potion class :(
}
