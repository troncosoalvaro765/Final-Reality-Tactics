package cl.uchile.dcc
package classes

import items.weapons.Bow
import items.Item // Esta notacion la puso sola IntelliJ

class Archer extends EntClass {
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían variar)
  var hp: Int = 1
  var defensa: Int = 1
  var peso: Double = 1.0
  var arma: Item = new Bow("Arco") // Arma inicial de la clase

  override def getWeapon: Item = {
    arma
  }

  override def getHp: Int = {
    hp
  }

  override def getDefense: Int = {
    defensa
  }

  override def getWeight: Double = {
    peso
  }
}
