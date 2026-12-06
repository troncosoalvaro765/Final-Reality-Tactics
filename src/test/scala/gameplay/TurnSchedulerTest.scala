package cl.uchile.dcc
package gameplay

import controller.TurnScheduler
import entities.{Enemy, Entity}
import entities.characters.nonMagical.{Archer, Knight}
import items.weapons.basic.Sword
import map.{GameMap, Tile}
import cl.uchile.dcc.TestSetup

import munit.FunSuite

class TurnSchedulerTest extends FunSuite with TestSetup {

  var map: GameMap = _
  var tile: Tile = _
  var knight: Knight = _  // no weapon: action bar maximum 5.0
  var archer: Archer = _  // no weapon: action bar maximum 3.0
  var enemy: Enemy = _    // action bar maximum 10.0
  var sched: TurnScheduler = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
    tile = map.getTile(1, 1).get
    knight = knightAt(tile)
    archer = archerAt(tile)
    enemy = enemyAt(tile)
    sched = new TurnScheduler(Seq(knight, archer, enemy))
  }

  // Registration

  test("A scheduler starts empty by default") {
    assert(new TurnScheduler().getEntityList.isEmpty)
  }

  test("A scheduler starts with the entities it was given, in order") {
    assertEquals(sched.getEntityList.toList, List[Entity](knight, archer, enemy))
  }

  test("An entity can be added to the scheduler") {
    val other = knightAt(tile, "Other")
    sched.addEntity(other)
    assertEquals(sched.getEntityList.toList, List[Entity](knight, archer, enemy, other))
  }

  test("Adding the same entity twice has no effect") {
    sched.addEntity(knight)
    assertEquals(sched.getEntityList.size, 3)
  }

  test("An entity can be removed from the scheduler") {
    sched.removeEntity(archer)
    assertEquals(sched.getEntityList.toList, List[Entity](knight, enemy))
  }

  test("Removing an entity that is not registered changes nothing") {
    sched.removeEntity(knightAt(tile, "Stranger"))
    assertEquals(sched.getEntityList.size, 3)
  }

  test("The returned entity list is a copy that does not follow later changes") {
    val before = sched.getEntityList
    sched.removeEntity(knight)
    assertEquals(before.size, 3)
    assertEquals(sched.getEntityList.size, 2)
  }

  // Action bar maximum, surplus and readiness

  test("The action bar maximum is the one of the entity") {
    assertEquals(sched.getActionBarMax(knight), 5.0)
    assertEquals(sched.getActionBarMax(archer), 3.0)
    assertEquals(sched.getActionBarMax(enemy), 10.0)
  }

  test("The action bar maximum of a character includes half its weapon's weight") {
    equipFromInventory(knight, new Sword("Sword", 10, 2.0))
    assertEquals(sched.getActionBarMax(knight), 6.0)
  }

  test("An action bar starts at zero") {
    assertEquals(knight.getActionBar, 0.0)
    assertEquals(enemy.getActionBar, 0.0)
  }

  test("The surplus is negative when the bar is not full") {
    knight.raiseActionBar(2.0)
    assertEquals(sched.getSurplus(knight), -3.0)
  }

  test("The surplus is zero when the bar is exactly full") {
    knight.raiseActionBar(5.0)
    assertEquals(sched.getSurplus(knight), 0.0)
  }

  test("The surplus is how much the bar exceeds the maximum") {
    knight.raiseActionBar(8.5)
    assertEquals(sched.getSurplus(knight), 3.5)
  }

  test("An entity with an incomplete bar is not ready") {
    assert(!sched.isActionBarCompleted(knight))
    knight.raiseActionBar(4.9)
    assert(!sched.isActionBarCompleted(knight))
  }

  test("An entity with a bar exactly at its maximum is ready") {
    knight.raiseActionBar(5.0)
    assert(sched.isActionBarCompleted(knight))
  }

  test("An entity with a bar above its maximum is ready") {
    knight.raiseActionBar(50.0)
    assert(sched.isActionBarCompleted(knight))
  }

  // Ready entities and ordering

  test("Nobody is ready at the start") {
    assert(sched.getReadyEntities.isEmpty)
    assertEquals(sched.getCurrentEntity, None)
  }

  test("Only the entities with a full bar are ready") {
    archer.raiseActionBar(3.0)
    knight.raiseActionBar(4.0)
    assertEquals(sched.getReadyEntities.toList, List[Entity](archer))
  }

  test("The ready entities are ordered by surplus, the largest first") {
    knight.raiseActionBar(5.0 + 10.0)  // surplus 10
    archer.raiseActionBar(3.0 + 30.0)  // surplus 30
    enemy.raiseActionBar(10.0 + 20.0)  // surplus 20
    assertEquals(sched.getReadyEntities.toList, List[Entity](archer, enemy, knight))
  }

  test("The ordering uses the surplus, not the size of the bar") {
    knight.raiseActionBar(12.0) // surplus 7
    enemy.raiseActionBar(15.0)  // bigger bar, but surplus 5
    assertEquals(sched.getReadyEntities.toList, List[Entity](knight, enemy))
  }

  test("Entities with the same surplus keep the order in which they were registered") {
    val first = archerAt(tile, "First")
    val second = archerAt(tile, "Second")
    val tied = new TurnScheduler(Seq(first, second))
    first.raiseActionBar(4.0)
    second.raiseActionBar(4.0)
    assertEquals(tied.getReadyEntities.toList, List[Entity](first, second))
    val reversed = new TurnScheduler(Seq(second, first))
    assertEquals(reversed.getReadyEntities.toList, List[Entity](second, first))
  }

  test("The current entity is the one with the largest surplus") {
    knight.raiseActionBar(10.0)  // surplus 5
    archer.raiseActionBar(28.0)  // surplus 25
    assertEquals(sched.getCurrentEntity, Some(archer: Entity))
  }

  test("A defeated entity is never ready, even with a full bar") {
    knight.raiseActionBar(100.0)
    knight.setHp(-100)
    archer.raiseActionBar(3.0)
    assertEquals(sched.getReadyEntities.toList, List[Entity](archer))
    assertEquals(sched.getCurrentEntity, Some(archer: Entity))
  }

  test("There is no current entity if the only full bar belongs to a defeated entity") {
    knight.raiseActionBar(100.0)
    knight.setHp(-100)
    assertEquals(sched.getCurrentEntity, None)
  }

  // Raising the bars

  test("All the bars are raised simultaneously") {
    sched.raiseActionBarsBy(2.0)
    assertEquals(knight.getActionBar, 2.0)
    assertEquals(archer.getActionBar, 2.0)
    assertEquals(enemy.getActionBar, 2.0)
  }

  test("Raising the bars accumulates") {
    sched.raiseActionBarsBy(3.0)
    sched.raiseActionBarsBy(2.5)
    assertEquals(knight.getActionBar, 5.5)
  }

  test("Defeated entities do not get their bar raised") {
    knight.setHp(-100)
    sched.raiseActionBarsBy(4.0)
    assertEquals(knight.getActionBar, 0.0)
    assertEquals(archer.getActionBar, 4.0)
  }

  test("The bars cannot be raised by zero") {
    intercept[IllegalArgumentException] {
      sched.raiseActionBarsBy(0.0)
    }
    assertEquals(knight.getActionBar, 0.0)
  }

  test("The bars cannot be raised by a negative amount") {
    intercept[IllegalArgumentException] {
      sched.raiseActionBarsBy(-1.0)
    }
    assertEquals(archer.getActionBar, 0.0)
  }

  test("Raising the bars of an empty scheduler does nothing") {
    new TurnScheduler().raiseActionBarsBy(1.0)
  }

  // Next entity

  test("The next entity is the first one whose bar fills") {
    assertEquals(sched.nextEntity(1.0), archer: Entity) // maximum 3.0
  }

  test("The bars are raised until one is full, all by the same amount") {
    sched.nextEntity(1.0)
    assertEquals(knight.getActionBar, 3.0)
    assertEquals(archer.getActionBar, 3.0)
    assertEquals(enemy.getActionBar, 3.0)
  }

  test("A bigger step can fill several bars and the largest surplus goes first") {
    // After one step of 6.0: knight surplus 1, archer surplus 3, enemy not ready
    assertEquals(sched.nextEntity(6.0), archer: Entity)
    assertEquals(sched.getReadyEntities.toList, List[Entity](archer, knight))
  }

  test("The next entity works with fractional steps") {
    assertEquals(sched.nextEntity(0.5), archer: Entity)
    assertEquals(archer.getActionBar, 3.0)
  }

  test("An entity that is already ready is returned without raising any bar") {
    knight.raiseActionBar(7.0)
    assertEquals(sched.nextEntity(1.0), knight: Entity)
    assertEquals(knight.getActionBar, 7.0)
    assertEquals(archer.getActionBar, 0.0)
  }

  test("Calling next entity twice without a reset returns the same entity") {
    val first = sched.nextEntity(1.0)
    assertEquals(sched.nextEntity(1.0), first)
    assertEquals(archer.getActionBar, 3.0)
  }

  test("Ties in the next entity go to the entity registered first") {
    val first = archerAt(tile, "First")
    val second = archerAt(tile, "Second")
    val tied = new TurnScheduler(Seq(first, second))
    assertEquals(tied.nextEntity(1.0), first: Entity)
  }

  test("A defeated entity with a full bar is skipped when giving the turn") {
    knight.raiseActionBar(100.0)
    knight.setHp(-100)
    assertEquals(sched.nextEntity(1.0), archer: Entity)
    assertEquals(knight.getActionBar, 100.0) // its bar is not touched
  }

  test("The next entity keeps going if the first entities to fill are removed") {
    sched.removeEntity(archer)
    assertEquals(sched.nextEntity(1.0), knight: Entity) // maximum 5.0
  }

  test("The next entity of an empty scheduler throws instead of looping forever") {
    intercept[IllegalStateException] {
      new TurnScheduler().nextEntity(1.0)
    }
  }

  test("The next entity throws if every entity is defeated") {
    for (e <- Seq[Entity](knight, archer, enemy))
      e.setHp(-100)
    intercept[IllegalStateException] {
      sched.nextEntity(1.0)
    }
  }

  test("The next entity rejects a step that is not positive") {
    intercept[IllegalArgumentException] {
      sched.nextEntity(0.0)
    }
    intercept[IllegalArgumentException] {
      sched.nextEntity(-2.0)
    }
  }

  // Resetting

  test("An action bar can be emptied") {
    knight.raiseActionBar(10.0)
    sched.resetActionBar(knight)
    assertEquals(knight.getActionBar, 0.0)
  }

  test("Emptying one bar does not affect the others") {
    sched.raiseActionBarsBy(7.0)
    sched.resetActionBar(knight)
    assertEquals(archer.getActionBar, 7.0)
    assertEquals(enemy.getActionBar, 7.0)
  }

  test("After the turn ends and the bar is emptied, the entity is not ready any more") {
    val current = sched.nextEntity(1.0)
    sched.resetActionBar(current)
    assert(!sched.isActionBarCompleted(current))
    assert(!sched.getReadyEntities.contains(current))
  }

  test("The turns follow the weights over several rounds") {
    // Archer fills every 3 units, knight every 5, enemy every 10
    val order = scala.collection.mutable.ArrayBuffer[Entity]()
    for (_ <- 1 to 4) {
      val current = sched.nextEntity(1.0)
      order += current
      sched.resetActionBar(current)
    }
    // t=3: archer. t=5: knight. t=6: archer (bar 3 since t=3). t=9: archer.
    assertEquals(order.toList, List[Entity](archer, knight, archer, archer))
  }
}