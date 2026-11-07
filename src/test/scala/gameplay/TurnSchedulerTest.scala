package cl.uchile.dcc
package gameplay

import entities.{Enemy, Entity}
import controller.TurnScheduler
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.entities.characters.magical.{BlackMage, WhiteMage}
import cl.uchile.dcc.entities.characters.nonMagical.{Archer, Knight}
import munit.FunSuite

import scala.collection.mutable.ArrayBuffer

class TurnSchedulerTest extends FunSuite {

  var char1: Character = _
  var char2: Character = _
  var char3: Character = _
  var enemy1: Enemy = _

  var charList: ArrayBuffer[Character] = _
  var enemyList: ArrayBuffer[Enemy] = _

  var sched: TurnScheduler = _

  override def beforeEach(context: BeforeEach): Unit = {
    char1 = new Character("Knight", new Knight)
    char2 = new Character("Archer", new Archer)
    char3 = new Character("White Mage", new WhiteMage)
    enemy1 = new Enemy("Black Mage", new BlackMage)

    charList = ArrayBuffer()
    enemyList = ArrayBuffer()

    sched = new TurnScheduler(charList, enemyList)
  }

  // TESTS

  // Getters

  test("An entity can be added to the scheduler") {
    sched.addEntToList(char3)
    assert(sched.getEntityList.contains(char3))
  }

  test("An entity can be removed from the scheduler") {
    sched.removeEntFromList(char1)
    assert(!sched.getEntityList.contains(char1))
  }

  test("Se obtiene el máximo de la barra de acción de una unidad") {
    assertEquals(sched.getActionBarMax(char1), char1.getActionBarMax)
    assertEquals(sched.getActionBarMax(char2), char2.getActionBarMax)
  }

  // Action bar stuff

  test("An action bar starts at 0") {
    assertEquals(char1.getActionBar, 0.0)
    assertEquals(enemy1.getActionBar, 0.0)
  }

  test("An action bar is raised correctly") {
    sched.raiseActionBarsBy(3.0)
    sched.raiseActionBarsBy(2.0)
    assertEquals(char1.getActionBar, 5.0)
  }

  test("An Action bar can be restarted") {
    sched.raiseActionBarsBy(10.0)
    sched.resetActionBar(char1)
    assertEquals(char1.getActionBar, 0.0)
    // The others aren't changed
    assertEquals(char2.getActionBar, 10.0)
  }

  test("All bars are raised simultaneously") {
    sched.raiseActionBarsBy(7.0)
    assertEquals(char1.getActionBar, 7.0)
    assertEquals(char2.getActionBar, 7.0)
    assertEquals(enemy1.getActionBar, 7.0)
  }

  test("An entity with an incomplete bar is not ready") {
    assert(!sched.isActionBarCompleted(char1))
  }

  test("An entity with a full action bar is ready") {
    char1.raiseActionBar(char1.getActionBarMax)
    assert(sched.isActionBarCompleted(char1))
  }

  // Entities ready are ordered by surplus

  test("The turn-ready entities are returned in order") {
    char1.raiseActionBar(char1.getActionBarMax + 10.0)
    char2.raiseActionBar(char2.getActionBarMax + 30.0)
    enemy1.raiseActionBar(enemy1.getActionBarMax + 20.0)

    val ready = sched.getReadyEntities
    assertEquals(ready.toList, List[Entity](char2, enemy1, char1))
  }

  // The first character to move is the one with the biggest surplus

  test("The turn corresponds to the entity with the biggest surplus") {
    char1.raiseActionBar(char1.getActionBarMax + 5.0)
    char2.raiseActionBar(char2.getActionBarMax + 25.0)
    assertEquals(sched.getCurrentEntity, char2: Entity)
  }
}