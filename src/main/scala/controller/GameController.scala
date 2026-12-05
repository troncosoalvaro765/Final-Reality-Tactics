package cl.uchile.dcc
package controller

import entities.characters.Character
import factories.characters.{CharacterClass, CharacterFactory}
import factories.enemies.EnemyFactory
import factories.potions.*
import factories.weapons.*
import map.Tile

import scala.util.Random

class GameController(turnScheduler: TurnScheduler,
                     characterFactory: CharacterFactory,
                     enemyFactory: EnemyFactory,
                     weaponFactory: WeaponFactory,
                     potionFactory: PotionFactory,
                     random: Random = new Random()) {

  private val characterPlayer: Player = new Player("Characters")
  private val enemyPlayer: Player = new Player("Enemies")

  private val weaponTypes: Seq[WeaponType] = Seq(SwordType, DaggerType, BowType, WandType, StaffType)
  private val potionTypes: Seq[PotionType] = Seq(HealingType, StrengthType, ManaType, MagicalStrengthType)

  private def between(min: Int, max: Int): Int = min + random.nextInt(max - min + 1)
  private def pick[A](sequence: Seq[A]): A = sequence(random.nextInt(sequence.size))

  /** Creates both sides, with random stats,items and positions on the map.
   *
   * @param kinds the class of each character to create.
   * @param numEnemies how many enemies to create.
   * @param tiles the tiles of the map; each unit is placed on a different random one.
   * @throws IllegalArgumentException if there are fewer tiles than units.
   */
  def initializeTeams(kinds: Seq[CharacterClass], numEnemies: Int, tiles: Seq[Tile]): Unit = {
    if !(numEnemies >= 0) then throw new IllegalArgumentException

    val shuffled = random.shuffle(tiles)
    kinds.zip(shuffled).zipWithIndex.foreach { case ((kind, tile), i) =>
      val character = createCharacter(kind, s"$kind-$i", tile)
      characterPlayer.addEntity(character)
      turnScheduler.addEntity(character)
    }
    shuffled.slice(kinds.size, kinds.size + numEnemies).zipWithIndex.foreach { case (tile, i) =>
      val enemy = enemyFactory.create(
        s"Enemy-$i", tile, between(80, 150), between(10, 30), between(1, 10), between(10, 40))
      enemyPlayer.addEntity(enemy)
      turnScheduler.addEntity(enemy)
    }
  }

  /** Creates a character, fills its inventory and equips one of its weapons. */
  private def createCharacter(kind: CharacterClass, name: String, tile: Tile): Character = {
    val character = characterFactory.create(kind, name, tile, between(80, 150), between(60, 150))

    // Only weapon types the character can equip (Table 1 lives in character.allowedWeapons)
    val usableWeapons = weaponTypes.filter(t => character.allowedWeapons.contains(t.weaponClass))
    val weapons = Seq.fill(between(1, 3))(createWeapon(pick(usableWeapons)))

    // Magic potions only for magic characters
    val usablePotions = potionTypes.filter(t => !t.isMagical || kind.isMagical)
    val potions = Seq.fill(between(0, 3))(potionFactory.create(pick(usablePotions), "Potion"))
  
    for (w <- weapons)
      character.addItem(w)
    for (p <- potions)
      character.addItem(p)
    
    weapons.head.equipTo(character)
    character
  }

  private def createWeapon(kind: WeaponType) =
    weaponFactory.create(kind, kind.toString, between(10, 30), between(20, 100) / 10.0, between(10, 30))
}