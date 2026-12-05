package cl.uchile.dcc
package factories.characters

/** The classes a character can have. */
sealed trait CharacterClass {
  /** True if characters of this class have mana. */
  def isMagical: Boolean
}
case object KnightClass extends CharacterClass { val isMagical = false }
case object ArcherClass extends CharacterClass { val isMagical = false }
case object ThiefClass extends CharacterClass { val isMagical = false }
case object BlackMageClass extends CharacterClass { val isMagical = true }
case object WhiteMageClass extends CharacterClass { val isMagical = true }