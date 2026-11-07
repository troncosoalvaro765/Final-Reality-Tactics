package cl.uchile.dcc
package entities.characters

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
import cl.uchile.dcc.exceptions.{InvalidWeaponException, NoWeaponException}
import cl.uchile.dcc.items.potions.Potion
import cl.uchile.dcc.items.weapons.basic.NoWeapon

import scala.collection.mutable

abstract class Character(override val name: String, currentTile: Tile, override val maxHp: Int = 1) 
  extends AEntity(name, currentTile) with PotionTarget{
  // Characters can also receive the effects of potions

  var weapon: Weapon
  val allowedWeapons: mutable.Set[Class[_ <: Weapon]] = mutable.Set()

  var actionBarMax: Double = weight + (0.5 * weapon.getWeight)
  var actionBar: Double = 0
  
  // Getters
  def getWeapon: Weapon = weapon
  def getMaxHp: Int = maxHp

  // Setters
  def setWeapon(newWeapon: Weapon): Unit =
    checkCanAct()
    if (!allowedWeapons.contains(weapon.getClass)) // I couldn't think of anything that wasn't getClass :(
      throw InvalidWeaponException(this, newWeapon)
    weapon = newWeapon
  
  // All characters are able to equip weapons
  possibleActions += classOf[EquipWeapon]
  possibleActions += classOf[ItemAction]

  // All characters have an inventory
  var inventory: Set[Item] = Set()

  // ACTIONS
  // perform
  override def performEquip(action: EquipWeapon, target: Target): Unit =
    target.receiveEquip(action)
  
  override def performPotion(potion: UsePotion, target: Target): Unit =
    target.receivePotion(potion)

  override def performAttack(attack: Attack, target: Target): Unit =
    checkCanAct()
    target.checkCanReceiveAction()
    // I need to check that the character is holding a weapon
    if weapon.isInstanceOf[NoWeapon] then // I know IsInstanceOf is not cool this is temporary I hope
      throw NoWeaponException(this)
    
    target.receiveAttack(attack, attack.damage)

  // receive
  override def receivePotion(action: UsePotion): Unit =
    action.potion.useOn(this) // Depends on the potion class :(
  
  override def receiveEquip(action: EquipWeapon): Unit =
    this.setWeapon(action.weapon)
}
