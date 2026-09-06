package cl.uchile.dcc
package inicializaciones

import classes.{Arquero, Caballero, Clase, Ladron, MagoBlanco, MagoNegro}
import units.Personaje

import cl.uchile.dcc.utilizables.Utilizable
import cl.uchile.dcc.utilizables.armas.Varita
import munit.FunSuite

class PersonajeTest extends FunSuite {
  // Creo un personaje de cada clase para testear todo
  var caballero: Personaje = _
  var arquero: Personaje = _
  var ladron: Personaje = _
  var magoBlanco: Personaje = _
  var magoNegro: Personaje = _

  override def beforeEach(context: BeforeEach): Unit = {
    caballero = new Personaje("Caballero", new Caballero)
    arquero  = new Personaje("Arquero", new Arquero)
    ladron = new Personaje("Ladron", new Ladron)
    magoBlanco = new Personaje("MagoBlanco", new MagoBlanco)
    magoNegro = new Personaje("MagoNegro", new MagoNegro)
  }

  test("A Personaje has a name") {
    assertEquals(caballero.getNombre, "Caballero")
  }

  test("A Personaje has an Arma according to their Clase") {
    assert(magoBlanco.arma.isInstanceOf[Varita])
  }

  test("A Personaje has an Inventario") {
    assert(ladron.inventario.isInstanceOf[Set[Utilizable]])
  }

  test("A Personaje has stats") {
    assertEquals(arquero.getHp, 1)
    assertEquals(magoNegro.getDefensa, 1)
    assertEquals(caballero.getPeso, 1.0)
  }
}
