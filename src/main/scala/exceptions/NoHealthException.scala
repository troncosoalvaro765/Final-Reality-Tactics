package cl.uchile.dcc
package exceptions

import entities.Entity

/** An entity with no health points tried to act.
 *
 * @param entity the knocked out entity.
 */
case class NoHealthException(entity: Entity)
  extends GameplayException(s"${entity.name} is knocked out and can´t act!")