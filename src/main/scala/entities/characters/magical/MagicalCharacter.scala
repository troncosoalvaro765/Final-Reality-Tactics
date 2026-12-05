package cl.uchile.dcc
package entities.characters.magical

import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.spells.Spell
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.exceptions.{InsufficientManaException, InvalidActionException, NoMagicalWeaponException}
import cl.uchile.dcc.items.potions.{MagicalStrength, Mana}
import cl.uchile.dcc.items.weapons.magical.{Staff, Wand}

abstract class MagicalCharacter(name: String,
                                currentTile: Tile,
                                maxHp: Int = 1,
                                private val maxMana: Int,
                                defense: Double,
                                weight: Double) extends Character(name, currentTile, maxHp, defense, weight) {

  private var mana: Double = maxMana / 2.0

  allowedWeapons += classOf[Wand]
  allowedWeapons += classOf[Staff]
  
  def getMaxMana: Double = maxMana

  /** Alters the value of mana by a certain amount
   *
   * @param amount the amount mana is modified by
   */
  def setMana(amount: Double): Unit = {
    mana += amount
    if mana<0 then mana = 0
  }

  /** Checks that this character can cast a spell of the given cost, changing nothing.
   *
   * @throws NoHealthException         if the character is knocked out.
   * @throws NoMagicalWeaponException  if it has no magical weapon equipped.
   * @throws InsufficientManaException if its mana is lower than the cost.
   */
  protected def checkCanCast(cost: Double): Unit = {
    checkCanAct()
    if (!getWeapon.exists(_.isMagical)) throw NoMagicalWeaponException(this)
    if (mana < cost) throw InsufficientManaException(cost, mana)
  }

  private var spellMultiplier: Double = 1.0

  def getSpellMultiplier: Double = spellMultiplier

  override def receiveManaPotion(potion: Mana): Unit =
    setMana(getMaxMana * potion.restoreFraction)

  override def receiveMagicalStrengthPotion(potion: MagicalStrength): Unit =
    spellMultiplier = potion.multiplier

  /** Finishes a successful cast: spends the mana and uses up any Magical Strength boost. */
  protected def completeCast(cost: Double): Unit = {
    mana -= cost
    if mana<0 then mana = 0
    spellMultiplier = 1.0
  }

  override def performSpell(s: Spell, t: Target): Unit = {
    if (s.caster != this) throw InvalidActionException(this) // casting someone else's spell
    checkCanCast(s.manaCost)
    t.checkCanReceiveAction()
    t.receiveSpell(s)
    completeCast(s.manaCost)
  }
}
