package cl.uchile.dcc
package controller

import entities.characters.Character
import factories.characters.{CharacterClass, CharacterFactory}
import factories.enemies.EnemyFactory
import factories.potions.*
import factories.weapons.*
import map.Tile

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.Target
import cl.uchile.dcc.actions.itemActions.ItemAction
import cl.uchile.dcc.actions.standardActions.Attack
import cl.uchile.dcc.controller.observer.{Observer, Subject, DefeatedSignal}
import cl.uchile.dcc.entities.Entity
import cl.uchile.dcc.exceptions.InvalidTargetException

import scala.util.Random

/** Connects the model with the game flow: it owns both players, gives out the turns and decides
 * what is allowed.
 *
 * The controller is the only class that knows the teams. The model entities never access it,
 * so the rules that depend on teams (nobody attacks its own side, items are used only on
 * oneself) are checked here, before the action reaches the entity. It is also an
 * [[controller.observer.Observer]] of both players, to learn when one of them is defeated.
 *
 * A turn goes through three steps: [[startTurn]] picks the entity, [[executeAction]] performs
 * its action (repeatable until one succeeds) and the turn ends. The game is over as soon as one
 * side has no living entities.
 *
 * @param turnScheduler    decides which entity acts next.
 * @param characterFactory creates the characters of the player.
 * @param enemyFactory     creates the enemies.
 * @param weaponFactory    creates the weapons given to the characters.
 * @param potionFactory    creates the potions given to the characters.
 * @param random           source of randomness for the stats, items and positions; give it a
 *                         seed to get repeatable games.
 *
 * @example
 * {{{
 * val controller = new GameController(new TurnScheduler(), new CharacterFactory,
 *   new EnemyFactory, new WeaponFactory, new PotionFactory)
 * controller.initializeTeams(Seq(KnightClass, WhiteMageClass), 2, new GameMap(4, 4).getTiles)
 * val entity = controller.startTurn()
 * }}}
 */
class GameController(turnScheduler: TurnScheduler,
                     characterFactory: CharacterFactory,
                     enemyFactory: EnemyFactory,
                     weaponFactory: WeaponFactory,
                     potionFactory: PotionFactory,
                     random: Random = new Random()) extends Observer{

  private val characterPlayer: Player = new Player("Characters")
  private val enemyPlayer: Player = new Player("Enemies")
  private val players: Seq[Player] = Seq(characterPlayer, enemyPlayer)

  private var currentEntity: Option[Entity] = None
  private var gameOver: Boolean = false

  players.foreach(_.attach(this))

  private val weaponTypes: Seq[WeaponType] = Seq(SwordType, DaggerType, BowType, WandType, StaffType)
  private val potionTypes: Seq[PotionType] = Seq(HealingType, StrengthType, ManaType, MagicalStrengthType)

  private def between(min: Int, max: Int): Int = min + random.nextInt(max - min + 1)
  private def pick[A](sequence: Seq[A]): A = sequence(random.nextInt(sequence.size))

  // Getters

  /** Both players: first the one controlling the characters, then the one controlling the enemies. */
  def getPlayers: Seq[Player] = players

  /** The player the entity belongs to */
  def getOwner(entity: Entity): Option[Player] = players.find(_.owns(entity))

  /** The entity whose turn is currently on, if a turn has started and not ended. */
  def getCurrentEntity: Option[Entity] = currentEntity

  /** True once one of the players has been defeated. */
  def isGameOver: Boolean = gameOver

  /** The player that still has living entities after the game is over; None while the game is
   * running or if both sides were defeated at the same time (Can only happen with a Meteor). */
  def getWinner: Option[Player] =
    if (gameOver) players.find(!_.isDefeated) else None


  // Turn logic

  /** Gives the turn to the next entity.
   *
   * Raises all the bars until at least one entity is ready and picks the one with the largest excess.
   * Calling it again before the turn ends returns the same entity, so a failed action does not
   * change the turn.
   *
   * @throws IllegalStateException if the game is over.
   *  @throws IllegalStateException if the game is over or no living entity remains to take the turn.
   */
  def startTurn(): Entity = {
    if (gameOver) throw new IllegalStateException("The game is over")
    currentEntity.getOrElse {
      val next = turnScheduler.nextEntity(1.0)
      currentEntity = Some(next)
      next
    }
  }

  /** The current entity performs an action on a target.
   *
   * If the action completes, the turn ends: the entity's bar is emptied, defeated entities are
   * removed from combat and the end of the game is checked. If it throws a
   * [[exceptions.GameplayExceptions]], nothing changes and the entity keeps its turn.
   *
   * @throws IllegalStateException             if no turn has started.
   * @throws exceptions.InvalidTargetException if the action breaks a team rule.
   */
  def executeAction(action: Action, target: Target): Unit = {
    val entity = currentEntity.getOrElse(
      throw new IllegalStateException("No entity has the turn: call startTurn() first"))
    checkTargetRules(entity, action, target)
    entity.execute(action, target) // if this throws, the lines below never run
    endTurn(entity)
  }

  /** Rules about who can be the target, which depend on the teams and so live here. */
  private def checkTargetRules(entity: Entity, action: Action, target: Target): Unit =
    (action, target) match {
      // Attacks go against the enemy team
      case (_: Attack, victim: Entity) if getOwner(victim) == getOwner(entity) =>
        throw InvalidTargetException(action)
      // A entity equips and consumes its own items
      case (_: ItemAction, _) if target ne entity =>
        throw InvalidTargetException(action)
      case _ => ()
    }

  private def endTurn(entity: Entity): Unit = {
    turnScheduler.resetActionBar(entity)
    currentEntity = None
    removeDefeated()
  }

  /** Takes defeated entitys out of the scheduler and lets the players check their status. */
  private def removeDefeated(): Unit =
    players.foreach { player =>
      player.getEntities.filter(_.isDefeated).foreach(turnScheduler.removeEntity)
      player.checkDefeat()
    }

  override def update(subject: Subject, response: Any): Unit =
    response match {
      case DefeatedSignal(_) => gameOver = true
      case _ => ()
  }

  // Setup

  /** Adds a entity to its player and to the scheduler */
  private def register(player: Player, entity: Entity): Unit = {
    player.addEntity(entity)
    turnScheduler.addEntity(entity)
  }

  /** Creates both sides, with random stats,items and positions on the map.
   *
   * @param kinds the class of each character to create.
   * @param numEnemies how many enemies to create.
   * @param tiles the tiles of the map; each entity is placed on a different random one.
   * @throws IllegalArgumentException if there are fewer tiles than entities
   * @throws IllegalArgumentException if `numEnemies` is negative.
   */
  def initializeTeams(kinds: Seq[CharacterClass], numEnemies: Int, tiles: Seq[Tile]): Unit = {
    if !(numEnemies >= 0) then
      throw new IllegalArgumentException("The number of enemies can't be negative")
    if (tiles.size < kinds.size + numEnemies)
      throw new IllegalArgumentException("There are fewer tiles than entities")

    val shuffled = random.shuffle(tiles)
    kinds.zip(shuffled).zipWithIndex.foreach { case ((kind, tile), i) =>
      register(characterPlayer, createCharacter(kind, s"$kind-$i", tile))
    }
    shuffled.slice(kinds.size, kinds.size + numEnemies).zipWithIndex.foreach { case (tile, i) =>
      register(enemyPlayer, enemyFactory.create(
        s"Enemy-$i", tile, between(80, 150), between(10, 30), between(1, 10), between(10, 40)))
    }
  }

  /** Creates a character, fills its inventory and equips one of its weapons. */
  private def createCharacter(kind: CharacterClass, name: String, tile: Tile): Character = {
    val character = characterFactory.create(kind, name, tile, between(80, 150), between(60, 150))

    val usableWeapons = weaponTypes.filter(t => character.canEquip(t.weaponClass))
    val weapons = Seq.fill(between(1, 3))(createWeapon(pick(usableWeapons)))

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