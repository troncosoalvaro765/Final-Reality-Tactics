package cl.uchile.dcc
package exceptions

/** A mage doesn't have enough mana to cast a spell.
 *
 * @param required  the mana cost of the spell.
 * @param available the mana the caster had.
 */
case class InsufficientManaException(required: Double, available: Double)
  extends GameplayException(s"Insufficient mana: $required required")
