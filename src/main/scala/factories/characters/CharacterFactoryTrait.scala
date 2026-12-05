package cl.uchile.dcc
package factories.characters

import entities.characters.Character
import entities.characters.magical.*
import entities.characters.nonMagical.*
import factories.characters.CharacterClass
import map.Tile

/** Creates characters of the requested class.
 *
 * Clients: the game controller. The characters are created without weapon nor inventory;
 * the client is in charge of giving them their resources.
 */
trait CharacterFactoryTrait {

  /** Creates a character of the given class.
   *
   * @param kind the class of the character.
   * @param name the name of the character.
   * @param tile the tile where the character is placed.
   * @param maxHp the maximum health points.
   * @param maxMana the maximum mana points; ignored by non-magical classes.
   * @return a new character.
   */
  def create(kind: CharacterClass, name: String, tile: Tile, maxHp: Int, maxMana: Int = 0): Character
}
