package cl.uchile.dcc
package items.weapons

abstract class MagicalWeapon extends AWeapon {
  val magicDamage: Int
  
  override val isMagical: Boolean = true
  
  override def getMagicDamage: Int = magicDamage
}
