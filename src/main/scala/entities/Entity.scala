package cl.uchile.dcc
package units

import classes.Clase

trait Entity(nombre: String, clase: Clase) {
  var hp: Int = clase.getHp
  var defensa: Int = clase.getDefensa
  var peso: Double = clase.getPeso

  def getNombre: String

  def getHp: Int

  def getDefensa: Int

  def getPeso: Double
}