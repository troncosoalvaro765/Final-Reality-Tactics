package cl.uchile.dcc
package factories.enemies

import entities.Enemy

import cl.uchile.dcc.map.Tile

/** Creates enemies.
 *
 * Clients: the game controller.
 */
trait EnemyFactoryTrait {

  /** Creates an enemy.
   *
   * @param name the name of the enemy.
   * @param tile the tile where the enemy is placed.
   * @param maxHp the maximum health points.
   * @param attack the attack points.
   * @param defense the defense points.
   * @param weight the weight.
   * @return a new enemy.
   */
  def create(name: String, tile: Tile, maxHp: Int, attack: Int, defense: Int, weight: Double): Enemy
}
