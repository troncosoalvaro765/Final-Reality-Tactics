package cl.uchile.dcc
package items.weapons

abstract class MagicalWeapon extends AWeapon {
  val magicDamage: Int
  
  override def getMagicDamage: Int = magicDamage
}
