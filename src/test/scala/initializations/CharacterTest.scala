package cl.uchile.dcc
package initializations

import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.entities.characters.magical.{BlackMage, WhiteMage}
import cl.uchile.dcc.entities.characters.nonMagical.{Archer, Knight, Thief}

import cl.uchile.dcc.items.Item
import cl.uchile.dcc.items.weapons.magical.Wand
import munit.FunSuite

class CharacterTest extends FunSuite {
  // Creo un personaje de cada clase para testear todo
  var caballero: Character = _
  var arquero: Character = _
  var ladron: Character = _
  var magoBlanco: Character = _
  var magoNegro: Character = _

  override def beforeEach(context: BeforeEach): Unit = {
    caballero = new Character("Caballero", new Knight)
    arquero  = new Character("Arquero", new Archer)
    ladron = new Character("Ladron", new Thief)
    magoBlanco = new Character("MagoBlanco", new WhiteMage)
    magoNegro = new Character("MagoNegro", new BlackMage)
  }

  test("A Character has a name") {
    assertEquals(caballero.getName, "Caballero")
  }

  test("A Character has an weapon according to their class") {
    assert(magoBlanco.weapon.isInstanceOf[Wand])
  }

  test("A Character has an inventory") {
    assert(ladron.inventory.isInstanceOf[Set[Item]])
  }

  test("A Personaje has stats") {
    assertEquals(arquero.getHp, 1)
    assertEquals(magoNegro.getDefense, 1)
    assertEquals(caballero.getWeight, 1.0)
  }
}
