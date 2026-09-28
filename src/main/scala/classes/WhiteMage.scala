package cl.uchile.dcc
package classes

import cl.uchile.dcc.items.Item
import cl.uchile.dcc.items.weapons.Staff

class WhiteMage extends AEntityClass {
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían variar)
  var hp: Int = 1
  var defense: Int = 1
  var weight: Double = 1.0
  var weapon: Item = new Staff("Baston") // Arma inicial de la clase

}