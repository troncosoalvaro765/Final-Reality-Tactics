package cl.uchile.dcc
package entities.characters

import actions.Action
import actions.actionSystem.Target
import actions.spells.Spell
import entities.AEntity
import entities.characters.Character
import exceptions.{InsufficientManaException, InvalidActionException, NoMagicalWeaponException}
import items.Item
import items.potions.{MagicalStrength, Mana}
import items.weapons.Weapon
import items.weapons.magical.{Staff, Wand}
import map.Tile

/** A character with mana that can cast spells.
 *
 * It starts with half of its maximum mana. Spells need a magical weapon equipped and enough mana.
 *
 * @param name        the name of the character.
 * @param currentTile the tile where the character starts.
 * @param maxHp       the maximum health points.
 * @param maxMana     the maximum mana points.
 * @param defense     the defense points.
 * @param weight      the weight.
 */
abstract class MagicalCharacter(name: String,
                                currentTile: Tile,
                                maxHp: Int = 1,
                                private val maxMana: Int,
                                defense: Double,
                                weight: Double) extends Character(name, currentTile, maxHp, defense, weight) {

  private var mana: Double = maxMana / 2.0

  allowedWeapons += classOf[Wand]
  allowedWeapons += classOf[Staff]

  /** Maximum mana points. */
  def getMaxMana: Double = maxMana

  /** The current mana points. */
  def getMana: Double = mana

  /** Alters the value of mana by a certain amount
   *
   * @param amount the amount mana is modified by
   */
  def setMana(amount: Double): Unit = {
    mana = math.min(math.max(0.0, mana + amount), maxMana)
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

  /** The multiplier that applies to the magic damage of the next spell (1.0 if there is no boost). */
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
