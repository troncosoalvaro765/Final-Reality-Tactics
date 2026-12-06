package cl.uchile.dcc
package exceptions

import entities.Entity

/** An action was aimed at an entity that is already defeated.
 *
 * @param entity the knocked out target.
 */
case class DefeatedEntityException(entity: Entity)
  extends GameplayException(s"${entity.name} is knocked out and can´t act!")