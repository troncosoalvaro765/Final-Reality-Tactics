package cl.uchile.dcc

import entities.Enemy
import entities.characters.magical.{BlackMage, WhiteMage}
import entities.characters.nonMagical.Knight
import map.{GameMap, Tile}

import scala.util.Random

/** Small builders shared by the test suites, so each suite doesn't repeat the same setup. */
trait TestSetup {
  /** A map of the given size (3x3 by default). */
  def newMap(width: Int = 3, height: Int = 3): GameMap = new GameMap(width, height)

  /** A random generator with a fixed seed, so tests that use randomness are repeatable. */
  def newSeededRandom(seed: Long = 42L): Random = new Random(seed)

  def knightAt(tile: Tile, name: String = "Knight", maxHp: Int = 100): Knight =
    new Knight(name, tile, maxHp)

  def blackMageAt(tile: Tile, name: String = "BlackMage", maxHp: Int = 100,
                  maxMana: Int = 100): BlackMage =
    new BlackMage(name, tile, maxHp, maxMana)

  def whiteMageAt(tile: Tile, name: String = "WhiteMage", maxHp: Int = 100,
                  maxMana: Int = 100): WhiteMage =
    new WhiteMage(name, tile, maxHp, maxMana)

  def enemyAt(tile: Tile, name: String = "Enemy", maxHp: Int = 100, damage: Int = 20,
              defense: Double = 5.0, weight: Double = 10.0): Enemy =
    new Enemy(name, tile, maxHp, damage, defense, weight)
}
