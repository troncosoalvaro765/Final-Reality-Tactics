package cl.uchile.dcc
package controller

import entities.Entity

import cl.uchile.dcc.controller.observer.BaseSubject
import cl.uchile.dcc.entities.characters.Character

import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer


/** A side of the game: it controls a group of entities (characters or enemies).
 *
 * @param name the name of the player.
 */

class Player(private val name: String) extends BaseSubject {
  // A Set for entities, since there shouldn't be any repeated ones
  private val entities: ArrayBuffer[Entity] = ArrayBuffer()

  /** Adds an entity (character or enemy) to this player's side. */
  def addEntity(entity: Entity): Unit =
    entities += entity


  /** True if none of this player's entities is alive. */
  def isDefeated: Boolean = !entities.exists(_.getHp > 0)

  /** The name of the player. */
  def getName: String = name

  /** The entities controlled by this player. */
  def getEntities: ArrayBuffer[Entity] = entities
  
}
