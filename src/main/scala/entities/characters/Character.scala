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
import cl.uchile.dcc.exceptions.{InvalidPotionException, InvalidWeaponException, ItemNotInInventoryException, NoWeaponException}
import cl.uchile.dcc.items.potions.{MagicalStrength, Mana, Potion}
import cl.uchile.dcc.items.weapons.basic.{Bow, Dagger, Sword}
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}

import scala.collection.mutable

/** An entity controlled by the player that can carry an inventory, equip weapons and use
 * potions.
 *
 * Each concrete class defines its defense, its weight and the weapons it can equip (Table 1 of
 * the statement). Equipping and consuming are done through actions.
 *
 * @param name        the name of the character.
 * @param currentTile the tile where the character starts.
 * @param maxHp       the maximum health points.
 * @param defense     the defense points.
 * @param weight      the weight.
 */
abstract class Character(name: String,
                         currentTile: Tile,
                         maxHp: Int = 1,
                         defense: Double,
                         weight: Double) extends AEntity(name, currentTile, maxHp, defense, weight) with PotionTarget{
  // Characters can also receive the effects of potions

  protected var weapon: Option[Weapon] = None

  /** The classes of weapon this character may equip. */
  val allowedWeapons: mutable.Set[Class[_ <: Weapon]] = mutable.Set()
  protected var inventory: Set[Item] = Set()

  /** The action bar maximum: the unit's weight plus half the weight of its equipped weapon. */
  def getActionBarMax: Double =
    getWeight + 0.5 * getWeapon.map(_.getWeight).getOrElse(0.0)

  var actionBar: Double = 0

  /** True if this character's class may equip weapons of the given class (Table 1). */
  def canEquip(weaponClass: Class[_ <: Weapon]): Boolean =
    allowedWeapons.contains(weaponClass)

  // All characters are able to equip weapons and perform itemActions
  possibleActions += classOf[EquipWeapon]
  possibleActions += classOf[ItemAction]
  possibleActions += classOf[UsePotion]

  // Getters

  /** The equipped weapon, if any. */
  def getWeapon: Option[Weapon] = weapon

  /** The maximum health points. */
  def getMaxHp: Int = maxHp

  /** Adds an item to the inventory. */
  def addItem(item: Item): Unit = inventory += item

  /** Removes an item from the inventory; nothing happens if it is not there. */
  def removeItem(item: Item): Unit = inventory -= item

  /** True if the item is in the inventory. */
  def hasItem(item: Item): Boolean = inventory.contains(item)


  /** Equips a weapon
   *
   * The weapon must be in the inventory of this character. A failed equip keeps the previous weapon and its owner.
   *
   * @param newWeapon the weapon to equip; its class must be allowed for this character.
   * @throws exceptions.NoHealthException if the character is dead.
   * @throws exceptions.ItemNotInInventoryException if the weapon is not in the inventory.
   */
  def setWeapon(newWeapon: Weapon): Unit = {
    checkCanAct()
    if (!hasItem(newWeapon)) throw ItemNotInInventoryException(this, newWeapon)
    weapon.foreach(_.owner = None) // the old weapon is released
    newWeapon.setOwner(this)
    weapon = Some(newWeapon)
  }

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
    if weapon.isEmpty then
      throw NoWeaponException(this)
    target.receiveAttack(attack, getWeapon.map(_.getDamage).getOrElse(0))

  // receive

  /** Receives the effect of a mana potion; only mages can. @throws exceptions.
   *
   * InvalidPotionException for non-magical characters.
   */
  def receiveManaPotion(potion: Mana): Unit = throw InvalidPotionException(this, potion)

  def receiveMagicalStrengthPotion(potion: MagicalStrength): Unit =
    throw InvalidPotionException(this, potion)

  override def receivePotion(action: UsePotion): Unit = {
    checkCanAct()
    if (!hasItem(action.potion)) throw ItemNotInInventoryException(this, action.potion)
    action.potion.useOn(this) // may throw, and then the potion is not consumed
    removeItem(action.potion)
  }
  
  override def receiveEquip(action: EquipWeapon): Unit =
    action.weapon.equipTo(this)
  
  // Only characters can receive a heal spell
  override def receiveHeal(heal: Heal): Unit =
    this.setHp( (this.getMaxHp*0.2 + heal.getCasterBonus).asInstanceOf[Int] )
    
  // equip methods

  /** Equips a bow.
   *
   * @throws exceptions.InvalidWeaponException unless the class overrides it to allow bows.
   */
  def equipBow(bow:Bow): Unit = throw InvalidWeaponException(this, bow)
  def equipDagger(dagger:Dagger): Unit = throw InvalidWeaponException(this, dagger)
  def equipSword(sword:Sword): Unit = throw InvalidWeaponException(this, sword)
  def equipStaff(staff:Staff): Unit = throw InvalidWeaponException(this, staff)
  def equipWand(wand:Wand): Unit = throw InvalidWeaponException(this, wand)
}
