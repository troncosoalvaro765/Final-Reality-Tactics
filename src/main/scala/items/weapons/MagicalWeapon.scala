package cl.uchile.dcc
package items.weapons

/** Base class of the magical weapons: they are magical and have magic attack points.
 *
 * Their magic damage is the one spells use. Only the characters that can equip them (mages and
 * archers, depending on the type) can use them.
 */
abstract class MagicalWeapon extends AWeapon {

  /** The magic attack points. */
  val magicDamage: Int
  
  override val isMagical: Boolean = true
  
  override def getMagicDamage: Int = magicDamage
}
