package cl.uchile.dcc
package exceptions

import entities.Entity

case class DefeatedEntityException(entity: Entity)
  extends GameplayException(s"${entity.name} is knocked out and can´t act!")