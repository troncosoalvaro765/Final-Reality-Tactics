package cl.uchile.dcc
package classes

import cl.uchile.dcc.items.Item
import cl.uchile.dcc.items.weapons.Staff

class MagoBlanco extends EntClass {
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían variar)
  var hp: Int = 1
  var defensa: Int = 1
  var peso: Double = 1.0
  var arma: Item = new Staff("Baston") // Arma inicial de la clase

  override def getArma: Item = {
    arma
  }

  override def getHp: Int = {
    hp
  }

  override def getDefensa: Int = {
    defensa
  }

  override def getPeso: Double = {
    peso
  }
}