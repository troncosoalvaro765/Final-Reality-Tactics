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
import cl.uchile.dcc.actions.spells.{Heal, Spell}
import cl.uchile.dcc.actions.standardActions.{Attack, Move}
import cl.uchile.dcc.exceptions.{InvalidWeaponException, NoWeaponException}
import cl.uchile.dcc.items.potions.Potion
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}

import scala.collection.mutable

abstract class Character(override val name: String, currentTile: Tile, override val maxHp: Int = 1) 
  extends AEntity(name, currentTile, maxHp) with PotionTarget{
  // Characters can also receive the effects of potions

  var weapon: Option[Weapon]
  val allowedWeapons: mutable.Set[Class[_ <: Weapon]] = mutable.Set()

  var actionBarMax: Double = getWeight + 0.5 * getWeapon.map(_.getWeight).getOrElse(0.0)
  var actionBar: Double = 0

  // All characters are able to equip weapons and perform itemActions
  possibleActions += classOf[EquipWeapon]
  possibleActions += classOf[ItemAction]

  // All characters have an inventory
  var inventory: Set[Item] = Set()

  // Getters
  def getWeapon: Option[Weapon] = weapon
  def getMaxHp: Int = maxHp

  // Setters
  def setWeapon(newWeapon: Weapon): Unit =
    checkCanAct()
    weapon = Some(newWeapon)
  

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
    if weapon.isEmpty then // I know IsInstanceOf is not cool this is temporary I hope
      throw NoWeaponException(this)
    target.receiveAttack(attack, getWeapon.map(_.getDamage).getOrElse(0))

  // receive
  override def receivePotion(action: UsePotion): Unit =
    action.potion.useOn(this) // Depends on the potion class :(
  
  override def receiveEquip(action: EquipWeapon): Unit =
    action.weapon.equipTo(this)
  
  // Only characters can receive a heal spell
  def receiveHeal(heal: Heal): Unit =
    this.setHp( ((this.getHp*0.2) + heal.getCasterBonus).asInstanceOf[Int] )
    
  // equip methods

  def equipBow(bow:Bow): Unit = throw InvalidWeaponException(this, bow)
  def equipDagger(dagger:Dagger): Unit = throw InvalidWeaponException(this, dagger)
  def equipSword(sword:Sword): Unit = throw InvalidWeaponException(this, sword)
  def equipStaff(staff:Staff): Unit = throw InvalidWeaponException(this, staff)
  def equipWand(wand:Wand): Unit = throw InvalidWeaponException(this, wand)
}
