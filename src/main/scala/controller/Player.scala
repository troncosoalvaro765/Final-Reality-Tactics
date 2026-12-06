package cl.uchile.dcc
package controller

import entities.Entity

import cl.uchile.dcc.controller.observer.{BaseSubject, DefeatedSignal}
import cl.uchile.dcc.entities.characters.Character

import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer


/** A side of the game: it controls a group of entities (characters or enemies).
 *
 * A player is a [[controller.observer.Subject]]: when all its entities are defeated it notifies
 * its observers with a [[controller.observer.DefeatedSignal]], once. A player without entities
 * counts as defeated, since it has nothing alive.
 *
 * @param name the name of the player.
 */
class Player(private val name: String) extends BaseSubject {
  // ArrayBuffer keeps the order in which the units were added
  private val entities: ArrayBuffer[Entity] = ArrayBuffer()
  private var defeatNotified = false

  /** Adds an entity (character or enemy) to this player's side. */
  def addEntity(entity: Entity): Unit =
    if !entities.contains(entity) then
      entities += entity

  /** True if the entity belongs to this player. */
  def owns(entity: Entity): Boolean = entities.contains(entity)

  /** True if none of this player's entities is alive. */
  def isDefeated: Boolean = !entities.exists(_.getHp > 0)

  /** The name of the player. */
  def getName: String = name

  /** The entities controlled by this player, in the order they were added.
   *
   * Defeated entities are not removed from this list; use [[isDefeated]] or the entities'
   * own status to tell them apart.
   */
  def getEntities: ArrayBuffer[Entity] = entities

  /** Notifies the observers, once, if this player has just been defeated.
   * The controller calls this after every turn, so the notification is sent at the end of the
   * turn in which the last entity fell.
   * */
  def checkDefeat(): Unit =
    if (!defeatNotified && isDefeated) {
      defeatNotified = true
      notifyObservers(DefeatedSignal(this))
    }
}
