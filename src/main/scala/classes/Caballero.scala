package cl.uchile.dcc
package clases


import cl.uchile.dcc.utilizables.Utilizable
import cl.uchile.dcc.utilizables.armas.Espada

class Caballero extends Clase{
  // Valores Iniciales de la clase (A implementar luego, por ahora todos son 1 pero podrían variar)
  var hp: Int = 1
  var defensa: Int = 1
  var peso: Double = 1.0
  var arma: Utilizable = new Espada("Espada") // Arma inicial de la clase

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
