package cl.uchile.dcc
package inicializations

import controller.Player

import cl.uchile.dcc.entities.Entity
import munit.FunSuite

class PlayerTest extends FunSuite{
  // Creo un Jugador para los tests
  var J1: Player = _
  
  override def beforeEach(context: BeforeEach): Unit = {
    J1 = new Player("Alvaro")
  }
  
  test("A Player has a set of Units") {
    assert(J1.getEntities.isInstanceOf[Set[Entity]])
  }
  
  test("A Player is not defeated as it gets iniciated") {
    assert(!J1.isDefeated)
  }
}
