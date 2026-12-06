package cl.uchile.dcc
package TestDoubles

import factories.weapons.{WeaponFactory, WeaponType}
import items.weapons.Weapon

import scala.collection.mutable.ArrayBuffer

// RecordingPotionFactory and RecordingWeaponFactory are spies on the factories. 
// GameController.initializeTeams creates random potions and weapons and puts them in inventories,
// which are protected, so a test can't list their contents. Recording which types the controller requested
// lets us assert rules like "non-magical characters never get magical potions" and 
// "a thief only gets swords and daggers". They extend the real factories and call super.create, 
// so the game still works normally.

/** A weapon factory that remembers which types were requested. */
class RecordingWeaponFactory extends WeaponFactory {
  val created: ArrayBuffer[WeaponType] = ArrayBuffer()

  override def create(kind: WeaponType, name: String, damage: Int, weight: Double,
                      magicDamage: Int): Weapon = {
    created += kind
    super.create(kind, name, damage, weight, magicDamage)
  }
}