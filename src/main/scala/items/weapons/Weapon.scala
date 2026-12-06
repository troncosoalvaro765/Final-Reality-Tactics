package cl.uchile.dcc
package items.weapons

import entities.Entity
import cl.uchile.dcc.entities.characters.Character
import items.Item

/** An item that a character can equip to attack.
 *
 * A weapon has attack points, a weight and, once equipped, an owner. Common weapons have no
 * magic attack points; magical weapons add them, and they are used to compute spell damage.
 * Which weapons a character can equip depends on its class (Table 1 of the statement).
 */
trait Weapon extends Item{

  /** The attack points. */
  val damage: Int

  /** The weight, which adds half of itself to the action bar maximum of its owner. */
  val weight: Double

  /** The entity currently holding the weapon, if any. */
  var owner: Option[Entity]

  /** True if the weapon has magic attack points. */
  val isMagical: Boolean

  /** Equips this weapon on the character, by calling the `equip` method that matches its type.
   *
   * @param character the character that equips the weapon.
   * @throws exceptions.InvalidWeaponException      if the class of the character can't equip it.
   * @throws exceptions.ItemNotInInventoryException if the weapon is not in the inventory.
   * @throws exceptions.NoHealthException           if the character is knocked out.
   */
  def equipTo(character: Character): Unit

  /** The attack points. */
  def getDamage: Int

  /** The weight. */
  def getWeight: Double

  /** The entity holding the weapon, or None if nobody has equipped it. */
  def getOwner: Option[Entity]

  /** The magic attack points, used to compute the damage of spells (0 if not magical). */
  def getMagicDamage: Int

  /** Sets the entity that holds the weapon.
   *
   * @param owner the new owner.
   */
  def setOwner(owner: Entity): Unit
}
