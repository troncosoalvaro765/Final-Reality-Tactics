package cl.uchile.dcc
package exceptions

case class InsufficientManaException(required: Double, available: Double)
  extends GameplayException(s"Insufficient mana: $required required")
