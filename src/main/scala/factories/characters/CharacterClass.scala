package cl.uchile.dcc
package factories.characters

/** The classes a character can have. */
sealed trait CharacterClass {
  /** True if characters of this class have mana. */
  def isMagical: Boolean
}

/** A knight: a non-magical character that can equip swords, daggers and bows. */
case object KnightClass extends CharacterClass { val isMagical = false }

/** An archer: a non-magical character that can equip bows, swords and wands. */
case object ArcherClass extends CharacterClass { val isMagical = false }

/** A thief: a non-magical character that can equip daggers and swords. */
case object ThiefClass extends CharacterClass { val isMagical = false }

/** A black mage: a magical character that casts Thunder and Meteor. */
case object BlackMageClass extends CharacterClass { val isMagical = true }

/** A white mage: a magical character that casts Heal and Purify. */
case object WhiteMageClass extends CharacterClass { val isMagical = true }