package cl.uchile.dcc
package factories.potions

/** The types of potion that can be created. */
sealed trait PotionType {
  /** True if only magic characters are affected by this potion. */
  def isMagical: Boolean
}

/** Type of a [[items.potions.Healing]] potion, usable by any character. */
case object HealingType extends PotionType { val isMagical = false }
case object StrengthType extends PotionType { val isMagical = false }
case object ManaType extends PotionType { val isMagical = true }
case object MagicalStrengthType extends PotionType { val isMagical = true }
