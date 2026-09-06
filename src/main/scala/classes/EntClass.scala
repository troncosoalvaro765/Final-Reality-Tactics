package cl.uchile.dcc
package classes

import utilizables.Utilizable

trait EntClass {
  // Aquí irán las cosas que pueda hacer una clase (Aún no hay nada)
  def getArma: Utilizable
  def getHp: Int
  def getDefensa: Int
  def getPeso: Double
}
