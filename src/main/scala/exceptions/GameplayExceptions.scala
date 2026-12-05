package cl.uchile.dcc
package exceptions

import entities.Entity
import entities.characters.Character
import entities.characters.magical.MagicalCharacter
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Source
import cl.uchile.dcc.controller.Player
import cl.uchile.dcc.items.Item
import cl.uchile.dcc.items.potions.Potion

// REMEMBER: Make specific files for different exceptions

abstract class GameplayExceptions(message: String) extends Exception(message)

case class InvalidMoveException(from: Tile, to: Tile)
  extends GameplayExceptions(s"Invalid move: the target tile is not adjacent")

case class NoHealthException(entity: Entity)
  extends GameplayExceptions(s"${entity.name} is knocked out and can´t act!")

case class InsufficientManaException(required: Double, available: Double)
  extends GameplayExceptions(s"Insufficient mana: $required required")

case class DefeatedEntityException(entity: Entity)
  extends GameplayExceptions(s"${entity.name} is knocked out and can´t act!")

case class InvalidSpellTargetException(spell: String, expected: String)
  extends GameplayExceptions(s"$spell can only be aimed at an entity or a tile!")

case class NoWeaponException(character: Character)
  extends GameplayExceptions(s"${character.name} doesn't have a weapon!")

case class NoMagicalWeaponException(character: MagicalCharacter)
  extends GameplayExceptions(s"${character.name} needs a MagicalWeapon in order to cast spells")

case class InvalidWeaponException(character: Character, weapon: Weapon)
  extends GameplayExceptions(s"${character.name} can't equip ${weapon.name}")

case class InvalidActionException(source: Source)
  extends GameplayExceptions(s"${source.name} can´t execute this action!")

// I still have to implement tests for this one!!
// And all of the next ones as well!!
case class DefeatedSignal(player: Player)
  extends GameplayExceptions(s"${player.getName} was defeated!")

case class ItemNotInInventoryException(character: Character, item: Item)
  extends GameplayExceptions(s"${character.name} doesn't have ${item.name} in the inventory")

case class InvalidPotionException(character: Character, potion: Potion)
  extends GameplayExceptions(s"${character.name} can't use ${potion.name}")

case class InvalidTargetException(action: Action)
  extends GameplayExceptions(s"This target can't receive ${action.name}")
