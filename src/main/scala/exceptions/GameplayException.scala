package cl.uchile.dcc
package exceptions

import entities.Entity
import entities.characters.{Character, MagicalCharacter}
import items.weapons.Weapon
import map.Tile


abstract class GameplayException(message: String) extends Exception(message)