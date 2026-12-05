package cl.uchile.dcc
package initializations

import controller.Player
import controller.observer.{DefeatedSignal, Observer, Subject}
import entities.Entity
import entities.characters.nonMagical.Knight
import map.Tile
import cl.uchile.dcc.{RecordingObserver, SimpleSubject, TestSetup}
import munit.FunSuite

import scala.collection.mutable.ArrayBuffer

class PlayerTest extends FunSuite with TestSetup {

  var tile: Tile = _
  var player: Player = _
  var first: Knight = _
  var second: Knight = _

  override def beforeEach(context: BeforeEach): Unit = {
    tile = newMap(2, 2).getTile(1, 1).get
    player = new Player("Alvaro")
    first = knightAt(tile, "First")
    second = knightAt(tile, "Second")
  }

  // ---------- Player ----------

  test("A player has a name") {
    assertEquals(player.getName, "Alvaro")
  }

  test("A new player controls no entities") {
    assert(player.getEntities.isEmpty)
  }

  test("A player can add entities and owns them") {
    player.addEntity(first)
    assert(player.owns(first))
    assert(!player.owns(second))
    assertEquals(player.getEntities.toList, List[Entity](first))
  }

  test("A player keeps its entities in the order they were added") {
    player.addEntity(second)
    player.addEntity(first)
    assertEquals(player.getEntities.toList, List[Entity](second, first))
  }

  test("Adding the same entity twice keeps a single entry") {
    player.addEntity(first)
    player.addEntity(first)
    assertEquals(player.getEntities.size, 1)
  }

  test("A player is defeated when none of its entities is alive") {
    player.addEntity(first)
    player.addEntity(second)
    assert(!player.isDefeated)
    first.setHp(-100)
    assert(!player.isDefeated) // one is still alive
    second.setHp(-100)
    assert(player.isDefeated)
  }

  test("A player with one health point left is not defeated") {
    player.addEntity(first)
    first.setHp(-99)
    assert(!player.isDefeated)
  }

  test("A player without entities counts as defeated, since it has nothing alive") {
    assert(player.isDefeated)
  }

  // ---------- Player notifications ----------

  test("A player does not notify while it still has living entities") {
    val observer = new RecordingObserver
    player.attach(observer)
    player.addEntity(first)
    player.checkDefeat()
    assert(observer.received.isEmpty)
  }

  test("A player notifies its observers when it is defeated") {
    val observer = new RecordingObserver
    player.attach(observer)
    player.addEntity(first)
    first.setHp(-100)
    player.checkDefeat()
    assertEquals(observer.received.size, 1)
    assert(observer.received.head._1 eq player)
    assertEquals(observer.received.head._2, DefeatedSignal(player): Any)
  }

  test("A defeated player notifies only once, however many times it is checked") {
    val observer = new RecordingObserver
    player.attach(observer)
    player.addEntity(first)
    first.setHp(-100)
    player.checkDefeat()
    player.checkDefeat()
    player.checkDefeat()
    assertEquals(observer.received.size, 1)
  }

  test("Every observer of a player gets the defeat") {
    val a = new RecordingObserver
    val b = new RecordingObserver
    player.attach(a)
    player.attach(b)
    player.addEntity(first)
    first.setHp(-100)
    player.checkDefeat()
    assertEquals(a.received.size, 1)
    assertEquals(b.received.size, 1)
  }

  test("A detached observer is not told about the defeat") {
    val observer = new RecordingObserver
    player.attach(observer)
    player.detach(observer)
    player.addEntity(first)
    first.setHp(-100)
    player.checkDefeat()
    assert(observer.received.isEmpty)
  }

  test("The defeat signal knows its player and compares by player") {
    val other = new Player("Other")
    assert(DefeatedSignal(player).player eq player)
    assertEquals(DefeatedSignal(player), DefeatedSignal(player))
    assertNotEquals(DefeatedSignal(player), DefeatedSignal(other))
  }

  // ---------- BaseSubject ----------

  test("A subject sends itself and the message to its observers") {
    val subject = new SimpleSubject
    val observer = new RecordingObserver
    subject.attach(observer)
    subject.notifyObservers("hello")
    assertEquals(observer.received.size, 1)
    assert(observer.received.head._1 eq subject)
    assertEquals(observer.received.head._2, "hello": Any)
  }

  test("Notifying without observers does nothing") {
    new SimpleSubject().notifyObservers("hello")
  }

  test("An observer attached twice is notified once") {
    val subject = new SimpleSubject
    val observer = new RecordingObserver
    subject.attach(observer)
    subject.attach(observer)
    subject.notifyObservers("hello")
    assertEquals(observer.received.size, 1)
  }

  test("A detached observer stops receiving messages") {
    val subject = new SimpleSubject
    val observer = new RecordingObserver
    subject.attach(observer)
    subject.notifyObservers("one")
    subject.detach(observer)
    subject.notifyObservers("two")
    assertEquals(observer.received.map(_._2).toList, List[Any]("one"))
  }

  test("Detaching an observer that was never attached changes nothing") {
    val subject = new SimpleSubject
    val attached = new RecordingObserver
    subject.attach(attached)
    subject.detach(new RecordingObserver)
    subject.notifyObservers("hello")
    assertEquals(attached.received.size, 1)
  }

  test("Observers are notified in the order they were attached") {
    val subject = new SimpleSubject
    val log = ArrayBuffer[String]()
    for (tag <- Seq("A", "B", "C"))
      subject.attach(new Observer {
        override def update(source: Subject, response: Any): Unit = log += tag
      })
    subject.notifyObservers("hello")
    assertEquals(log.toList, List("A", "B", "C"))
  }

  test("A subject can send any kind of message") {
    val subject = new SimpleSubject
    val observer = new RecordingObserver
    subject.attach(observer)
    subject.notifyObservers(42)
    subject.notifyObservers(DefeatedSignal(player))
    assertEquals(observer.received.map(_._2).toList, List[Any](42, DefeatedSignal(player)))
  }
}
