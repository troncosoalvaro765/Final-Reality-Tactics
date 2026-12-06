package cl.uchile.dcc
package TestDoubles

import factories.potions.{PotionFactory, PotionType}
import items.potions.Potion

import scala.collection.mutable.ArrayBuffer

// RecordingPotionFactory and RecordingWeaponFactory are spies on the factories. 
// GameController.initializeTeams creates random potions and weapons and puts them in inventories,
// which are protected, so a test can't list their contents. Recording which types the controller requested
// lets us assert rules like "non-magical characters never get magical potions" and 
// "a thief only gets swords and daggers". They extend the real factories and call super.create, 
// so the game still works normally.

/** A potion factory that remembers which types were requested. */
class RecordingPotionFactory extends PotionFactory {
  val created: ArrayBuffer[PotionType] = ArrayBuffer()

  override def create(kind: PotionType, name: String): Potion = {
    created += kind
    super.create(kind, name)
  }
}