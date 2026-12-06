package cl.uchile.dcc
package factories.potions

import factories.potions.{HealingType, MagicalStrengthType, ManaType, PotionType, StrengthType}
import items.potions.*

/** Standard potion factory.
 *
 * Creates the potion class that matches the requested [[PotionType]].
 */
class PotionFactory extends PotionFactoryTrait {

  override def create(kind: PotionType, name: String): Potion =
    kind match {
      case HealingType => new Healing(name)
      case StrengthType => new Strength(name)
      case ManaType => new Mana(name)
      case MagicalStrengthType => new MagicalStrength(name)
    }
}