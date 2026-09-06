package cl.uchile.dcc
package controller

import units.Unidad

class Jugador(nombre: String) {
  // Conjunto con unidades (No se deben repetir)
  var unidades: Set[Unidad] = Set[Unidad]()
  var derrotado: Boolean = false
  
  def getUnidades(): Unit = {
    unidades
  }
}
