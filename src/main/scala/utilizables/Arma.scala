package cl.uchile.dcc
package utilizables

import unidades.Personaje

trait Arma extends Utilizable {
  val nombre: String
  val daño: Int
  val peso: Int
  var dueño: Personaje
}
