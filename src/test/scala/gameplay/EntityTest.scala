package cl.uchile.dcc
package gameplay

import actions.Action
import actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import actions.standardActions.{Attack, Move}
import entities.{Enemy, Entity}
import entities.characters.nonMagical.Knight
import exceptions.{DefeatedEntityException, InvalidActionException, InvalidMoveException,
  NoHealthException, NoWeaponException}
import items.weapons.basic.Sword
import map.{GameMap, Tile}
import cl.uchile.dcc.TestSetup

import munit.FunSuite

class EntityTest extends FunSuite with TestSetup {

  var map: GameMap = _
  var tileA: Tile = _ // (1, 1)
  var tileB: Tile = _ // (2, 1), adjacent to tileA
  var tileFar: Tile = _ // (3, 3), not adjacent to tileA
  var knight: Knight = _
  var enemy: Enemy = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
    tileA = map.getTile(1, 1).get
    tileB = map.getTile(2, 1).get
    tileFar = map.getTile(3, 3).get
    knight = knightAt(tileA) // hp 100, defense 4.0, weight 5.0
    enemy = enemyAt(tileFar) // hp 100, damage 20, defense 5.0, weight 10.0
  }

  private def equipSword(damage: Int = 30): Sword = {
    val sword = new Sword("Sword", damage, 2.0)
    equipFromInventory(knight, sword)
    sword
  }

  // Stats 

  test("An entity has a name, health, defense and weight") {
    assertEquals(enemy.getName, "Enemy")
    assertEquals(enemy.getHp, 100)
    assertEquals(enemy.getDefense, 5.0)
    assertEquals(enemy.getWeight, 10.0)
    assertEquals(knight.getName, "Knight")
    assertEquals(knight.getDefense, 4.0)
    assertEquals(knight.getWeight, 5.0)
  }

  test("An entity starts with full health and is not defeated") {
    assertEquals(knight.getHp, 100)
    assert(!knight.isDefeated)
  }

  test("An entity knows its current tile") {
    assertEquals(knight.getCurrentTile, tileA)
    assertEquals(enemy.getCurrentTile, tileFar)
  }

  // HP

  test("setHp changes the health by a signed amount") {
    knight.setHp(-30)
    assertEquals(knight.getHp, 70)
    knight.setHp(10)
    assertEquals(knight.getHp, 80)
    knight.setHp(0)
    assertEquals(knight.getHp, 80)
  }

  test("Health never goes above the maximum") {
    knight.setHp(-10)
    knight.setHp(50)
    assertEquals(knight.getHp, 100)
  }

  test("Health never goes below zero") {
    knight.setHp(-500)
    assertEquals(knight.getHp, 0)
  }

  test("An entity with zero health is defeated") {
    knight.setHp(-100)
    assert(knight.isDefeated)
  }

  test("An entity with one health point is not defeated") {
    knight.setHp(-99)
    assertEquals(knight.getHp, 1)
    assert(!knight.isDefeated)
  }

  test("setDefense changes the defense by a signed amount") {
    knight.setDefense(2.5)
    assertEquals(knight.getDefense, 6.5)
    knight.setDefense(-1.5)
    assertEquals(knight.getDefense, 5.0)
  }

  // Receiving attacks 

  test("An attack inflicts damage minus defense") {
    enemy.receiveAttack(new Attack("Attack"), 30)
    assertEquals(enemy.getHp, 75) // 30 - 5
  }

  test("An attack weaker than the defense inflicts no damage") {
    enemy.receiveAttack(new Attack("Attack"), 3)
    assertEquals(enemy.getHp, 100)
  }

  test("An attack equal to the defense inflicts no damage") {
    enemy.receiveAttack(new Attack("Attack"), 5)
    assertEquals(enemy.getHp, 100)
  }

  test("An attack that brings the health to exactly zero defeats the entity") {
    val weak = enemyAt(tileFar, maxHp = 25)
    weak.receiveAttack(new Attack("Attack"), 30) // 25 damage
    assertEquals(weak.getHp, 0)
    assert(weak.isDefeated)
  }

  test("Overkill damage leaves the health at zero, not negative") {
    enemy.receiveAttack(new Attack("Attack"), 1000)
    assertEquals(enemy.getHp, 0)
    assert(enemy.isDefeated)
  }

  test("A defeated entity is removed from its tile") {
    assert(tileFar.getEntities.contains(enemy))
    enemy.receiveAttack(new Attack("Attack"), 1000)
    assert(!tileFar.getEntities.contains(enemy))
  }

  test("A entity that survives an attack stays on its tile") {
    enemy.receiveAttack(new Attack("Attack"), 30)
    assert(tileFar.getEntities.contains(enemy))
  }

  // Attacking through the action system

  test("An enemy attack inflicts its attack points minus the target's defense") {
    enemy.execute(new Attack("Attack"), knight)
    assertEquals(knight.getHp, 84) // 20 - 4
  }

  test("A character attack inflicts its weapon's damage minus the target's defense") {
    equipSword(30)
    knight.execute(new Attack("Attack"), enemy)
    assertEquals(enemy.getHp, 75) // 30 - 5
  }

  test("A character without a weapon cannot attack and the target is unharmed") {
    intercept[NoWeaponException] {
      knight.execute(new Attack("Attack"), enemy)
    }
    assertEquals(enemy.getHp, 100)
  }

  test("A defeated entity cannot attack") {
    val defeatedEnemy = enemyAt(tileFar, name = "Weak")
    defeatedEnemy.setHp(-100)
    intercept[NoHealthException] {
      defeatedEnemy.execute(new Attack("Attack"), knight)
    }
    assertEquals(knight.getHp, 100) // the failed attack did nothing
  }

  test("A defeated entity cannot receive an attack") {
    equipSword()
    enemy.setHp(-100)
    intercept[DefeatedEntityException] {
      knight.execute(new Attack("Attack"), enemy)
    }
  }

  test("checkCanAct and checkCanReceiveAction only fail for defeated entitys") {
    knight.checkCanAct()
    knight.checkCanReceiveAction()
    knight.setHp(-100)
    intercept[NoHealthException] {
      knight.checkCanAct()
    }
    intercept[DefeatedEntityException] {
      knight.checkCanReceiveAction()
    }
  }

  // Moving 

  test("An entity can move to an adjacent tile") {
    knight.moveTo(tileB)
    assertEquals(knight.getCurrentTile, tileB)
  }

  test("Moving updates the entitys registered on both tiles") {
    knight.moveTo(tileB)
    assert(tileB.getEntities.contains(knight))
    assert(!tileA.getEntities.contains(knight))
  }

  test("An entity can move several tiles in a row") {
    knight.moveTo(tileB)
    knight.moveTo(map.getTile(2, 2).get)
    knight.moveTo(map.getTile(3, 2).get)
    assertEquals(knight.getCurrentTile.getCoords, (3, 2))
  }

  test("Moving to a non-adjacent tile throws and changes nothing") {
    intercept[InvalidMoveException] {
      knight.moveTo(tileFar)
    }
    assertEquals(knight.getCurrentTile, tileA)
    assert(tileA.getEntities.contains(knight))
    assert(!tileFar.getEntities.contains(knight))
  }

  test("Moving to the same tile throws, since a tile is not adjacent to itself") {
    intercept[InvalidMoveException] {
      knight.moveTo(tileA)
    }
    assertEquals(knight.getCurrentTile, tileA)
  }

  test("A defeated entity cannot move and stays where it is") {
    knight.setHp(-100)
    intercept[NoHealthException] {
      knight.moveTo(tileB)
    }
    assertEquals(knight.getCurrentTile, tileA)
    assert(!tileB.getEntities.contains(knight))
  }

  // Moving through the action system

  test("The Move action moves the entity to the target tile") {
    knight.execute(new Move("Move", knight), tileB)
    assertEquals(knight.getCurrentTile, tileB)
    assert(tileB.getEntities.contains(knight))
    assert(!tileA.getEntities.contains(knight))
  }

  test("An enemy can also use the Move action") {
    val adjacentToEnemy = map.getTile(3, 2).get
    enemy.execute(new Move("Move", enemy), adjacentToEnemy)
    assertEquals(enemy.getCurrentTile, adjacentToEnemy)
  }

  test("The Move action to a non-adjacent tile throws and the entity stays") {
    intercept[InvalidMoveException] {
      knight.execute(new Move("Move", knight), tileFar)
    }
    assertEquals(knight.getCurrentTile, tileA)
  }

  test("A entity cannot execute a Move that belongs to another entity") {
    intercept[InvalidActionException] {
      knight.execute(new Move("Move", enemy), tileB)
    }
    assertEquals(enemy.getCurrentTile, tileFar)
    assertEquals(knight.getCurrentTile, tileA)
  }

  test("A defeated entity cannot execute the Move action") {
    knight.setHp(-100)
    intercept[NoHealthException] {
      knight.execute(new Move("Move", knight), tileB)
    }
    assertEquals(knight.getCurrentTile, tileA)
  }

  test("The Move action cannot be aimed at something that is not a tile") {
    intercept[exceptions.InvalidTargetException] {
      knight.execute(new Move("Move", knight), enemy)
    }
    assertEquals(knight.getCurrentTile, tileA)
  }

  // Possible actions

  test("Every entity can move and attack") {
    assert(enemy.getPossibleActions.contains(classOf[Move]))
    assert(enemy.getPossibleActions.contains(classOf[Attack]))
    assert(knight.getPossibleActions.contains(classOf[Move]))
    assert(knight.getPossibleActions.contains(classOf[Attack]))
  }

  test("An enemy can do nothing besides moving and attacking") {
    assertEquals(enemy.getPossibleActions.size, 2)
    assert(!enemy.getPossibleActions.contains(classOf[EquipWeapon]))
    assert(!enemy.getPossibleActions.contains(classOf[UsePotion]))
    assert(!enemy.getPossibleActions.contains(classOf[ItemAction]))
  }

  test("A character can also equip weapons and use items") {
    assert(knight.getPossibleActions.contains(classOf[EquipWeapon]))
    assert(knight.getPossibleActions.contains(classOf[UsePotion]))
    assert(knight.getPossibleActions.contains(classOf[ItemAction]))
  }

  test("getAction finds an action the entity can perform and nothing else") {
    assertEquals(enemy.getAction(classOf[Move]), Some(classOf[Move]))
    assertEquals(enemy.getAction(classOf[EquipWeapon]), None)
  }

  // Action bar 

  test("The action bar starts at zero") {
    assertEquals(knight.getActionBar, 0.0)
    assertEquals(enemy.getActionBar, 0.0)
  }

  test("The action bar accumulates what it is raised by") {
    knight.raiseActionBar(3.0)
    knight.raiseActionBar(2.5)
    assertEquals(knight.getActionBar, 5.5)
  }

  test("The action bar can be emptied") {
    knight.raiseActionBar(7.0)
    knight.resetActionBar
    assertEquals(knight.getActionBar, 0.0)
  }

  test("Raising one entity's bar does not affect another") {
    knight.raiseActionBar(4.0)
    assertEquals(enemy.getActionBar, 0.0)
  }

  test("An enemy's action bar maximum is its weight") {
    assertEquals(enemy.getActionBarMax, 10.0)
  }

  test("A character without a weapon has its weight as action bar maximum") {
    assertEquals(knight.getActionBarMax, 5.0)
  }

}
