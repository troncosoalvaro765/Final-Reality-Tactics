package cl.uchile.dcc
package factories.characters

import entities.characters.Character
import factories.characters.{ArcherClass, BlackMageClass, CharacterClass, KnightClass, ThiefClass, WhiteMageClass}
import factories.potions.PotionFactoryTrait
import map.Tile

import cl.uchile.dcc.entities.characters.magical.*
import cl.uchile.dcc.entities.characters.nonMagical.*
import cl.uchile.dcc.factories.weapons.WeaponFactoryTrait

import scala.util.Random

/** Standard character factory.
 *
 * Creates the character class that matches the requested [[CharacterClass]]. The new character
 * has no weapon and an empty inventory; the client gives it its resources.
 */
class CharacterFactory extends CharacterFactoryTrait {

  override def create(kind: CharacterClass, name: String, tile: Tile, maxHp: Int,
                      maxMana: Int = 0): Character =
    kind match {
      case KnightClass    => new Knight(name, tile, maxHp)
      case ArcherClass    => new Archer(name, tile, maxHp)
      case ThiefClass     => new Thief(name, tile, maxHp)
      case BlackMageClass => new BlackMage(name, tile, maxHp, maxMana)
      case WhiteMageClass => new WhiteMage(name, tile, maxHp, maxMana)
    }
}