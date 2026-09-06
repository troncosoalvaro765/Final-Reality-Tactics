package cl.uchile.dcc
package inicializaciones

import controller.Jugador

import cl.uchile.dcc.units.Unidad
import munit.FunSuite

class JugadorTest extends FunSuite{
  // Creo un Jugador para los tests
  var J1: Jugador = _
  
  override def beforeEach(context: BeforeEach): Unit = {
    J1 = new Jugador("Alvaro")
  }
  
  test("A Jugador has a set of Unidades") {
    assert(J1.unidades.isInstanceOf[Set[Unidad]])
  }
  
  test("A Jugador is not derrotado as it gets iniciated") {
    assert(!J1.derrotado)
  }
}
