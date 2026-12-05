package cl.uchile.dcc
package gameplay

import actions.itemActions.{EquipWeapon, UsePotion}
import actions.spells.{Meteor, Thunder}
import actions.standardActions.{Attack, Move}
import controller.{GameController, Player, TurnScheduler}
import controller.observer.DefeatedSignal
import entities.{Enemy, Entity}
import entities.characters.{Character, MagicalCharacter}
import entities.characters.magical.{BlackMage}
import entities.characters.nonMagical.{Archer, Knight, Thief}
import exceptions.{InsufficientManaException, InvalidActionException, InvalidMoveException,
  InvalidTargetException, ItemNotInInventoryException, NoWeaponException}
import factories.characters.{ArcherClass, BlackMageClass, CharacterClass, CharacterFactory,
  KnightClass, ThiefClass, WhiteMageClass}
import factories.enemies.EnemyFactory
import factories.potions.{PotionFactory, PotionType}
import factories.weapons.{DaggerType, SwordType, WeaponFactory, WeaponType}
import items.potions.{Healing, Potion}
import items.weapons.Weapon
import items.weapons.basic.{Dagger, Sword}
import items.weapons.magical.Staff
import map.GameMap
import cl.uchile.dcc.{RecordingPotionFactory, RecordingWeaponFactory, TestSetup}

import munit.FunSuite

import scala.collection.mutable.ArrayBuffer
import scala.util.Random

class ControllerTest extends FunSuite with TestSetup {

  var gameMap: GameMap = _
  var scheduler: TurnScheduler = _
  var game: GameController = _
  var knight: Knight = _  // (1, 1), sword: action bar maximum 6
  var ally: Knight = _    // (2, 1), sword: action bar maximum 6
  var enemy: Enemy = _    // (3, 3), hp 100, attack 20, defense 5, action bar maximum 10
  var enemy2: Enemy = _   // (3, 2), same stats

  override def beforeEach(context: BeforeEach): Unit = {
    gameMap = newMap(3, 3)
    val (sched, ctrl) = build()
    scheduler = sched
    game = ctrl
    knight = knightAt(gameMap.getTile(1, 1).get, "Knight")
    ally = knightAt(gameMap.getTile(2, 1).get, "Ally")
    enemy = enemyAt(gameMap.getTile(3, 3).get, "Enemy")
    enemy2 = enemyAt(gameMap.getTile(3, 2).get, "Enemy2")
    equipFromInventory(knight, new Sword("Sword", 30, 2.0))
    equipFromInventory(ally, new Sword("Sword", 30, 2.0))
    register(characterSide, knight)
    register(characterSide, ally)
    register(enemySide, enemy)
    register(enemySide, enemy2)
  }

  // ---------- Helpers ----------

  private def build(random: Random = newSeededRandom(),
                    weapons: WeaponFactory = new WeaponFactory,
                    potions: PotionFactory = new PotionFactory): (TurnScheduler, GameController) = {
    val sched = new TurnScheduler()
    (sched, new GameController(sched, new CharacterFactory, new EnemyFactory, weapons, potions,
      random))
  }

  private def characterSide: Player = game.getPlayers(0)
  private def enemySide: Player = game.getPlayers(1)

  /** Adds an entity to a player and to the scheduler, as the controller does when it sets up. */
  private def register(player: Player, entity: Entity): Unit = {
    player.addEntity(entity)
    scheduler.addEntity(entity)
  }

  /** Fills the bar of the entity far beyond its maximum, so it gets the next turn. */
  private def giveTurnTo(entity: Entity): Unit = {
    entity.raiseActionBar(1000.0)
    assertEquals(game.startTurn(), entity)
  }

  private def addMage(): BlackMage = {
    val mage = blackMageAt(gameMap.getTile(2, 2).get, "Mage") // mana 50 / 100
    equipFromInventory(mage, new Staff("Staff", 6, 2.0, 20))
    register(characterSide, mage)
    mage
  }

  // ---------- Players ----------

  test("The controller has two players: the characters and the enemies") {
    assertEquals(game.getPlayers.size, 2)
    assertEquals(characterSide.getName, "Characters")
    assertEquals(enemySide.getName, "Enemies")
  }

  test("A new controller has no current entity, is not over and has no winner") {
    val (_, fresh) = build()
    assertEquals(fresh.getCurrentEntity, None)
    assert(!fresh.isGameOver)
    assertEquals(fresh.getWinner, None)
  }

  test("The owner of an entity is the player that controls it") {
    assertEquals(game.getOwner(knight), Some(characterSide))
    assertEquals(game.getOwner(enemy), Some(enemySide))
  }

  test("An entity that is registered nowhere has no owner") {
    assertEquals(game.getOwner(knightAt(gameMap.getTile(1, 3).get, "Stranger")), None)
  }

  // ---------- Starting a turn ----------

  test("The first turn goes to the entity whose bar fills first") {
    assertEquals(game.startTurn(), knight: Entity)
    assertEquals(game.getCurrentEntity, Some(knight))
  }

  test("Starting a turn raises every bar until one is full") {
    game.startTurn()
    for (e <- Seq[Entity](knight, ally, enemy, enemy2))
      assertEquals(e.getActionBar, 6.0)
  }

  test("When several entities fill their bar together, the first registered goes first") {
    assertEquals(game.startTurn(), knight: Entity) // the ally has the same maximum
  }

  test("Starting a turn again returns the same entity and does not raise the bars again") {
    val current = game.startTurn()
    assertEquals(game.startTurn(), current)
    assertEquals(knight.getActionBar, 6.0)
    assertEquals(enemy.getActionBar, 6.0)
  }

  test("An entity that is already ready gets the turn without raising any bar") {
    ally.raiseActionBar(10.0)
    assertEquals(game.startTurn(), ally: Entity)
    assertEquals(knight.getActionBar, 0.0)
    assertEquals(enemy.getActionBar, 0.0)
  }

  test("The ready entity with the largest surplus goes first") {
    knight.raiseActionBar(8.0) // surplus 2
    ally.raiseActionBar(10.0)  // surplus 4
    assertEquals(game.startTurn(), ally: Entity)
  }

  test("The controller cannot start a turn when there are no entities") {
    val (_, fresh) = build()
    intercept[IllegalStateException] {
      fresh.startTurn()
    }
  }

  // ---------- Executing actions ----------

  test("Executing an action without a turn started throws") {
    intercept[IllegalStateException] {
      game.executeAction(new Move("Move", knight), gameMap.getTile(1, 2).get)
    }
  }

  test("A successful action ends the turn and empties the bar of the entity") {
    game.startTurn()
    game.executeAction(new Move("Move", knight), gameMap.getTile(1, 2).get)
    assertEquals(knight.getCurrentTile.getCoords, (1, 2))
    assertEquals(game.getCurrentEntity, None)
    assertEquals(knight.getActionBar, 0.0)
    assertEquals(enemy.getActionBar, 6.0) // the others keep their bars
  }

  test("After a turn ends, the next ready entity gets the turn") {
    game.startTurn()
    game.executeAction(new Move("Move", knight), gameMap.getTile(1, 2).get)
    assertEquals(game.startTurn(), ally: Entity)
  }

  test("A failed action keeps the turn, the bar and the position") {
    game.startTurn()
    val far = gameMap.getTile(3, 1).get // not adjacent to (1, 1)
    intercept[InvalidMoveException] {
      game.executeAction(new Move("Move", knight), far)
    }
    assertEquals(game.getCurrentEntity, Some(knight))
    assertEquals(game.startTurn(), knight: Entity)
    assertEquals(knight.getActionBar, 6.0)
    assertEquals(knight.getCurrentTile.getCoords, (1, 1))
  }

  test("After a failed action the entity can try again") {
    game.startTurn()
    intercept[InvalidMoveException] {
      game.executeAction(new Move("Move", knight), gameMap.getTile(3, 1).get)
    }
    game.executeAction(new Move("Move", knight), gameMap.getTile(1, 2).get)
    assertEquals(knight.getCurrentTile.getCoords, (1, 2))
    assertEquals(game.getCurrentEntity, None)
  }

  test("An entity cannot execute a Move that belongs to another entity") {
    game.startTurn()
    intercept[InvalidActionException] {
      game.executeAction(new Move("Move", ally), gameMap.getTile(2, 2).get)
    }
    assertEquals(game.getCurrentEntity, Some(knight))
    assertEquals(ally.getCurrentTile.getCoords, (2, 1))
  }

  // ---------- Attacks and teams ----------

  test("A character attacks an enemy with the damage of its weapon") {
    giveTurnTo(knight)
    game.executeAction(new Attack("Attack"), enemy)
    assertEquals(enemy.getHp, 75) // 30 - 5
    assertEquals(game.getCurrentEntity, None)
    assertEquals(knight.getActionBar, 0.0)
  }

  test("An enemy attacks a character with its attack points") {
    giveTurnTo(enemy)
    game.executeAction(new Attack("Attack"), knight)
    assertEquals(knight.getHp, 84) // 20 - 4
    assertEquals(enemy.getActionBar, 0.0)
  }

  test("An entity cannot attack a member of its own team and keeps the turn") {
    giveTurnTo(knight)
    val before = knight.getActionBar
    intercept[InvalidTargetException] {
      game.executeAction(new Attack("Attack"), ally)
    }
    assertEquals(ally.getHp, 100)
    assertEquals(game.getCurrentEntity, Some(knight))
    assertEquals(knight.getActionBar, before)
  }

  test("An entity cannot attack itself") {
    giveTurnTo(knight)
    intercept[InvalidTargetException] {
      game.executeAction(new Attack("Attack"), knight)
    }
    assertEquals(knight.getHp, 100)
    assertEquals(game.getCurrentEntity, Some(knight))
  }

  test("Enemies cannot attack each other") {
    giveTurnTo(enemy)
    intercept[InvalidTargetException] {
      game.executeAction(new Attack("Attack"), enemy2)
    }
    assertEquals(enemy2.getHp, 100)
    assertEquals(game.getCurrentEntity, Some(enemy))
  }

  test("An attack cannot be aimed at a tile and the turn is kept") {
    giveTurnTo(knight)
    intercept[InvalidTargetException] {
      game.executeAction(new Attack("Attack"), gameMap.getTile(3, 3).get)
    }
    assertEquals(game.getCurrentEntity, Some(knight))
  }

  test("A character without a weapon cannot attack and keeps the turn") {
    val thief = thiefAt(gameMap.getTile(2, 2).get)
    register(characterSide, thief)
    giveTurnTo(thief)
    intercept[NoWeaponException] {
      game.executeAction(new Attack("Attack"), enemy)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(game.getCurrentEntity, Some(thief))
  }

  // ---------- Items ----------

  test("A character can equip a weapon from its inventory, which ends the turn") {
    val dagger = new Dagger("Dagger", 10, 1.0)
    knight.addItem(dagger)
    giveTurnTo(knight)
    game.executeAction(new EquipWeapon("Equip", dagger), knight)
    assertEquals(knight.getWeapon, Some(dagger))
    assertEquals(game.getCurrentEntity, None)
  }

  test("A character cannot make another one equip a weapon and keeps the turn") {
    val dagger = new Dagger("Dagger", 10, 1.0)
    knight.addItem(dagger)
    ally.addItem(dagger)
    giveTurnTo(knight)
    intercept[InvalidTargetException] {
      game.executeAction(new EquipWeapon("Equip", dagger), ally)
    }
    assertNotEquals(ally.getWeapon, Some(dagger))
    assertEquals(game.getCurrentEntity, Some(knight))
  }

  test("A character can use a potion on itself, which ends the turn") {
    val potion = new Healing("Healing")
    knight.addItem(potion)
    knight.setHp(-50)
    giveTurnTo(knight)
    game.executeAction(new UsePotion("Use", potion), knight)
    assertEquals(knight.getHp, 70)
    assert(!knight.hasItem(potion))
    assertEquals(game.getCurrentEntity, None)
  }

  test("A potion cannot be used on another character and is kept") {
    val potion = new Healing("Healing")
    knight.addItem(potion)
    ally.setHp(-50)
    giveTurnTo(knight)
    intercept[InvalidTargetException] {
      game.executeAction(new UsePotion("Use", potion), ally)
    }
    assertEquals(ally.getHp, 50)
    assert(knight.hasItem(potion))
    assertEquals(game.getCurrentEntity, Some(knight))
  }

  test("Using a potion that is not in the inventory keeps the turn") {
    giveTurnTo(knight)
    intercept[ItemNotInInventoryException] {
      game.executeAction(new UsePotion("Use", new Healing("Healing")), knight)
    }
    assertEquals(game.getCurrentEntity, Some(knight))
  }

  test("An enemy cannot use items and keeps the turn") {
    giveTurnTo(enemy)
    intercept[InvalidActionException] {
      game.executeAction(new UsePotion("Use", new Healing("Healing")), enemy)
    }
    assertEquals(game.getCurrentEntity, Some(enemy))
  }

  // ---------- Spells ----------

  test("A spell ends the turn and spends the mana of the caster") {
    val mage = addMage()
    giveTurnTo(mage)
    game.executeAction(new Thunder("Thunder", mage), enemy)
    assertEquals(enemy.getHp, 80)
    assertEquals(mage.getMana, 30.0)
    assertEquals(game.getCurrentEntity, None)
    assertEquals(mage.getActionBar, 0.0)
  }

  test("A spell that cannot be paid keeps the turn") {
    val mage = addMage()
    mage.setMana(-50)
    giveTurnTo(mage)
    intercept[InsufficientManaException] {
      game.executeAction(new Thunder("Thunder", mage), enemy)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(game.getCurrentEntity, Some(mage))
  }

  // ---------- Defeats and end of the game ----------

  test("A defeated entity leaves the scheduler and its tile, but the game goes on") {
    enemy2.setHp(-90) // 10 hp left
    giveTurnTo(knight)
    game.executeAction(new Attack("Attack"), enemy2)
    assert(enemy2.isDefeated)
    assert(!scheduler.getEntityList.contains(enemy2))
    assert(!gameMap.getTile(3, 2).get.getEntities.contains(enemy2))
    assert(!game.isGameOver)
    assertEquals(game.getWinner, None)
  }

  test("The game ends when all the enemies are defeated and the characters win") {
    enemy.setHp(-99)
    enemy2.setHp(-99)
    giveTurnTo(knight)
    game.executeAction(new Attack("Attack"), enemy)
    assert(!game.isGameOver)
    giveTurnTo(ally)
    game.executeAction(new Attack("Attack"), enemy2)
    assert(game.isGameOver)
    assertEquals(game.getWinner, Some(characterSide))
  }

  test("The game ends when all the characters are defeated and the enemies win") {
    knight.setHp(-99)
    ally.setHp(-99)
    giveTurnTo(enemy)
    game.executeAction(new Attack("Attack"), knight)
    assert(!game.isGameOver)
    giveTurnTo(enemy)
    game.executeAction(new Attack("Attack"), ally)
    assert(game.isGameOver)
    assertEquals(game.getWinner, Some(enemySide))
  }

  test("No turn can start once the game is over") {
    enemy.setHp(-99)
    enemy2.setHp(-99)
    giveTurnTo(knight)
    game.executeAction(new Attack("Attack"), enemy)
    giveTurnTo(ally)
    game.executeAction(new Attack("Attack"), enemy2)
    intercept[IllegalStateException] {
      game.startTurn()
    }
  }

  test("A Meteor that defeats both sides at once ends the game with no winner") {
    val (sched, ctrl) = build()
    val tile = gameMap.getTile(2, 2).get
    val mage = blackMageAt(tile, "Mage", maxHp = 10)
    val doomed = enemyAt(tile, "Doomed", maxHp = 10)
    equipFromInventory(mage, new Staff("Staff", 6, 2.0, 20))
    ctrl.getPlayers(0).addEntity(mage)
    sched.addEntity(mage)
    ctrl.getPlayers(1).addEntity(doomed)
    sched.addEntity(doomed)
    mage.raiseActionBar(1000.0)
    assertEquals(ctrl.startTurn(), mage: Entity)
    ctrl.executeAction(new Meteor("Meteor", mage), tile)
    assert(mage.isDefeated)
    assert(doomed.isDefeated)
    assert(ctrl.isGameOver)
    assertEquals(ctrl.getWinner, None)
    assert(sched.getEntityList.isEmpty)
  }

  // ---------- Notifications ----------

  test("The controller ignores notifications that are not a defeat") {
    game.update(characterSide, "something else")
    assert(!game.isGameOver)
  }

  test("A defeat notification ends the game") {
    game.update(characterSide, DefeatedSignal(characterSide))
    assert(game.isGameOver)
  }

  // ---------- Initializing the teams ----------

  private val allClasses: Seq[CharacterClass] =
    Seq(KnightClass, ArcherClass, ThiefClass, BlackMageClass, WhiteMageClass)

  private def charactersOf(ctrl: GameController): Seq[Character] =
    ctrl.getPlayers(0).getEntities.collect { case c: Character => c }.toSeq

  private def enemiesOf(ctrl: GameController): Seq[Enemy] =
    ctrl.getPlayers(1).getEntities.collect { case e: Enemy => e }.toSeq

  test("initializeTeams creates one character per class and the requested enemies") {
    val (sched, ctrl) = build()
    ctrl.initializeTeams(allClasses, 3, gameMap.getTiles)
    assertEquals(charactersOf(ctrl).size, 5)
    assertEquals(enemiesOf(ctrl).size, 3)
    assertEquals(sched.getEntityList.size, 8)
  }

  test("initializeTeams creates the characters in the order of the classes") {
    val (_, ctrl) = build()
    ctrl.initializeTeams(allClasses, 0, gameMap.getTiles)
    val characters = charactersOf(ctrl)
    assert(characters(0).isInstanceOf[Knight])
    assert(characters(1).isInstanceOf[Archer])
    assert(characters(2).isInstanceOf[Thief])
    assert(characters(3).isInstanceOf[BlackMage])
    assert(characters(4).isInstanceOf[MagicalCharacter])
  }

  test("initializeTeams names the entities after their class or as enemies") {
    val (_, ctrl) = build()
    ctrl.initializeTeams(Seq(KnightClass, ThiefClass), 2, gameMap.getTiles)
    assertEquals(charactersOf(ctrl).map(_.getName).toList, List("KnightClass-0", "ThiefClass-1"))
    assertEquals(enemiesOf(ctrl).map(_.getName).toList, List("Enemy-0", "Enemy-1"))
  }

  test("initializeTeams registers every entity in its player, with the right owner") {
    val (sched, ctrl) = build()
    ctrl.initializeTeams(allClasses, 3, gameMap.getTiles)
    for (c <- charactersOf(ctrl)) {
      assertEquals(ctrl.getOwner(c), Some(ctrl.getPlayers(0)))
      assert(sched.getEntityList.contains(c))
    }
    for (e <- enemiesOf(ctrl)) {
      assertEquals(ctrl.getOwner(e), Some(ctrl.getPlayers(1)))
      assert(sched.getEntityList.contains(e))
    }
  }

  test("initializeTeams places every entity on a different tile") {
    val (_, ctrl) = build()
    ctrl.initializeTeams(allClasses, 3, gameMap.getTiles)
    val all = ctrl.getPlayers.flatMap(_.getEntities)
    assertEquals(all.map(_.getCurrentTile).toSet.size, 8)
    for (e <- all)
      assert(e.getCurrentTile.getEntities.contains(e))
  }

  test("initializeTeams works with exactly as many tiles as entities") {
    val small = newMap(2, 2)
    val (_, ctrl) = build()
    ctrl.initializeTeams(Seq(KnightClass, ThiefClass), 2, small.getTiles)
    assert(small.getTiles.forall(_.getEntities.size == 1))
  }

  test("initializeTeams with no enemies leaves the enemy player empty") {
    val (_, ctrl) = build()
    ctrl.initializeTeams(Seq(KnightClass), 0, gameMap.getTiles)
    assert(ctrl.getPlayers(1).getEntities.isEmpty)
    assertEquals(charactersOf(ctrl).size, 1)
  }

  test("initializeTeams with nothing to create registers nothing") {
    val (sched, ctrl) = build()
    ctrl.initializeTeams(Seq(), 0, gameMap.getTiles)
    assert(sched.getEntityList.isEmpty)
  }

  test("initializeTeams rejects a negative number of enemies and registers nothing") {
    val (sched, ctrl) = build()
    intercept[IllegalArgumentException] {
      ctrl.initializeTeams(allClasses, -1, gameMap.getTiles)
    }
    assert(sched.getEntityList.isEmpty)
    assert(ctrl.getPlayers.forall(_.getEntities.isEmpty))
  }

  test("initializeTeams rejects having fewer tiles than entities and registers nothing") {
    val small = newMap(2, 2) // 4 tiles for 5 entities
    val (sched, ctrl) = build()
    intercept[IllegalArgumentException] {
      ctrl.initializeTeams(Seq(KnightClass, ThiefClass, ArcherClass), 2, small.getTiles)
    }
    assert(sched.getEntityList.isEmpty)
    assert(small.getTiles.forall(_.getEntities.isEmpty))
  }

  test("Every created character has its health and mana inside the generated ranges") {
    for (seed <- 1L to 10L) {
      val (_, ctrl) = build(newSeededRandom(seed))
      ctrl.initializeTeams(allClasses, 0, newMap(3, 3).getTiles)
      for (c <- charactersOf(ctrl)) {
        assert(c.getHp >= 80 && c.getHp <= 150, s"seed $seed: ${c.getName}")
        c match {
          case m: MagicalCharacter =>
            assert(m.getMaxMana >= 60 && m.getMaxMana <= 150, s"seed $seed: ${m.getName}")
          case _ => ()
        }
      }
    }
  }

  test("Every created enemy has its stats inside the generated ranges") {
    for (seed <- 1L to 10L) {
      val (_, ctrl) = build(newSeededRandom(seed))
      ctrl.initializeTeams(Seq(), 4, newMap(3, 3).getTiles)
      for (e <- enemiesOf(ctrl)) {
        assert(e.getHp >= 80 && e.getHp <= 150, s"seed $seed")
        assert(e.damage >= 10 && e.damage <= 30, s"seed $seed")
        assert(e.getDefense >= 1 && e.getDefense <= 10, s"seed $seed")
        assert(e.getWeight >= 10 && e.getWeight <= 40, s"seed $seed")
      }
    }
  }

  test("Every created character holds and has equipped a weapon that its class allows") {
    for (seed <- 1L to 10L) {
      val (_, ctrl) = build(newSeededRandom(seed))
      ctrl.initializeTeams(allClasses, 0, newMap(3, 3).getTiles)
      for (c <- charactersOf(ctrl)) {
        val clue = s"seed $seed: ${c.getName}"
        assert(c.getWeapon.isDefined, clue)
        val weapon = c.getWeapon.get
        assert(c.canEquip(weapon.getClass), clue)
        assert(c.hasItem(weapon), clue)
        assertEquals(weapon.getOwner, Some(c), clue)
      }
    }
  }

  test("Characters only receive weapons that their class can equip") {
    for (seed <- 1L to 15L) {
      val weapons = new RecordingWeaponFactory
      val (_, ctrl) = build(newSeededRandom(seed), weapons)
      ctrl.initializeTeams(Seq(ThiefClass, ThiefClass, ThiefClass), 0, newMap(3, 3).getTiles)
      assert(weapons.created.nonEmpty, s"seed $seed")
      assert(weapons.created.forall(k => k == SwordType || k == DaggerType), s"seed $seed")
    }
  }

  test("Non-magical characters never receive magical potions") {
    var total = 0
    for (seed <- 1L to 15L) {
      val potions = new RecordingPotionFactory
      val (_, ctrl) = build(newSeededRandom(seed), potions = potions)
      ctrl.initializeTeams(Seq(ThiefClass, ThiefClass, ThiefClass), 0, newMap(3, 3).getTiles)
      total += potions.created.size
      assert(potions.created.forall(!_.isMagical), s"seed $seed")
    }
    assert(total > 0)
  }

  test("The same seed creates the same teams") {
    def summary(seed: Long): Seq[(String, Int, (Int, Int))] = {
      val (_, ctrl) = build(newSeededRandom(seed))
      ctrl.initializeTeams(allClasses, 3, newMap(3, 3).getTiles)
      ctrl.getPlayers.flatMap(_.getEntities)
        .map(e => (e.getName, e.getHp, e.getCurrentTile.getCoords)).toSeq
    }
    assertEquals(summary(7L), summary(7L))
  }

  test("After initializeTeams the first turn goes to the entity with the smallest action bar maximum") {
    for (seed <- 1L to 10L) {
      val (_, ctrl) = build(newSeededRandom(seed))
      ctrl.initializeTeams(allClasses, 3, newMap(3, 3).getTiles)
      val all = ctrl.getPlayers.flatMap(_.getEntities)
      // Ties go to the entity registered first, and minBy keeps the first minimum
      assertEquals(ctrl.startTurn(), all.minBy(_.getActionBarMax), s"seed $seed")
    }
  }

  test("A complete game played only with attacks always ends with a winner") {
    for (seed <- 1L to 5L) {
      val (_, ctrl) = build(newSeededRandom(seed))
      ctrl.initializeTeams(Seq(KnightClass, ArcherClass, BlackMageClass), 3, newMap(4, 4).getTiles)
      var turns = 0
      while (!ctrl.isGameOver && turns < 10000) {
        val current = ctrl.startTurn()
        val opponent = ctrl.getPlayers.find(!_.owns(current)).get
        val victim = opponent.getEntities.find(!_.isDefeated).get
        ctrl.executeAction(new Attack("Attack"), victim)
        turns += 1
      }
      assert(ctrl.isGameOver, s"seed $seed")
      assert(turns > 0, s"seed $seed")
      assert(ctrl.getWinner.isDefined, s"seed $seed")
      assert(!ctrl.getWinner.get.isDefeated, s"seed $seed")
      assert(ctrl.getPlayers.exists(_.isDefeated), s"seed $seed")
    }
  }
}
