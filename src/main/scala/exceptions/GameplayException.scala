package cl.uchile.dcc
package exceptions

import entities.Entity
import entities.characters.{Character, MagicalCharacter}
import items.weapons.Weapon
import map.Tile

/** Base class of the errors caused by an action that breaks a rule of the game.
 *
 * They are raised before the state changes, so when one is thrown nothing was modified and the
 * entity keeps its turn.
 *
 * @param message explains the reason of the failure.
 */
abstract class GameplayException(message: String) extends Exception(message)