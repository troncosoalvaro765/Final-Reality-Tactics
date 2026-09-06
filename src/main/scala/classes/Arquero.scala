package cl.uchile.dcc
package clases

import utilizables.armas.Arco
import cl.uchile.dcc.utilizables.Utilizable // Esta notacion la puso sola IntelliJ

class Arquero extends Clase {
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían variar)
  var hp: Int = 1
  var defensa: Int = 1
  var peso: Double = 1.0
  var arma: Utilizable = new Arco("Arco") // Arma inicial de la clase

  override def getArma: Utilizable = {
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
