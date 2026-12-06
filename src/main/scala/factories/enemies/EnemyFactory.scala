package cl.uchile.dcc
package factories.enemies

import entities.Enemy

import cl.uchile.dcc.map.Tile

/** Standard enemy factory.
 *
 * Creates an [[entities.Enemy]] with the given stats and places it on the given tile.
 */
class EnemyFactory extends EnemyFactoryTrait {
  override def create(name: String, tile: Tile, maxHp: Int, attack: Int, defense: Int,
                      weight: Double): Enemy =
    new Enemy(name, tile, maxHp, attack, defense, weight)
}
