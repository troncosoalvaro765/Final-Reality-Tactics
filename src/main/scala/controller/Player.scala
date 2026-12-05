package cl.uchile.dcc
package controller

import entities.Entity

import cl.uchile.dcc.controller.observer.{BaseSubject, DefeatedSignal}
import cl.uchile.dcc.entities.characters.Character

import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer


/** A side of the game: it controls a group of entities (characters or enemies).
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

  /** The entities controlled by this player. */
  def getEntities: ArrayBuffer[Entity] = entities

  /** Notifies the observers, once, if this player has just been defeated. */
  def checkDefeat(): Unit =
    if (!defeatNotified && isDefeated) {
      defeatNotified = true
      notifyObservers(DefeatedSignal(this))
    }
}
