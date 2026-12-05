package cl.uchile.dcc
package factories.potions

import entities.characters.Character
import factories.potions.PotionType
import items.potions.*

/** Creates potions of the requested type.
 *
 * Clients: the game controller.
 */
trait PotionFactoryTrait {

  /** Creates a potion of the given type.
   *
   * @param kind the type of potion to create.
   * @param name the name of the potion.
   * @return a new potion.
   */
  def create(kind: PotionType, name: String): Potion
}
