package cl.uchile.dcc

import map.Tile

import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.entities.classes.magical.MagicalCharacter
import cl.uchile.dcc.items.weapons.Weapon

abstract class GameplayExceptions(message: String) extends Exception(message) {

  case class InvalidMoveException(from: Tile, to: Tile)
    extends GameplayExceptions(s"Movimiento inválido: el tile destino no es adyacente al actual")

  case class NoHealthException(entity: Entity)
    extends GameplayExceptions(s"${entity.name} no tiene puntos de vida suficientes para actuar")

  case class InsufficientManaException(required: Int, available: Int)
    extends GameplayExceptions(s"Mana insuficiente: requiere $required, disponible $available")

  case class DefeatedEntityException(entity: Entity)
    extends GameplayExceptions(s"${entity.name} está derrotado y no puede recibir acciones")

  case class InvalidSpellTargetException(spell: String, expected: String)
    extends GameplayExceptions(s"$spell solo puede ser recibido por $expected")

  case class NoWeaponException(character: Character)
    extends GameplayExceptions(s"${character.name} no tiene un arma equipada para atacar")

  case class NoMagicalWeaponException(character: MagicalCharacter)
    extends GameplayExceptions(s"${character.name} necesita una MagicalWeapon para lanzar hechizos")

  case class InvalidWeaponException(character: Character, weapon: Weapon)
    extends GameplayExceptions(s"${character.name} no puede equipar ${weapon.name}")
  
}
