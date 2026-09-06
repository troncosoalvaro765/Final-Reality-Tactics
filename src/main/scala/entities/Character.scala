package cl.uchile.dcc
package units

import classes.Clase
import utilizables.Utilizable

class Character(nombre: String, clase: Clase) extends Entity(nombre, clase){
  // Todos los personajes comparten tener un slot de arma y un inventario con 
  // objetos de tipo "Utilizable"
  var arma: Utilizable = clase.getArma
  var inventario: Set[Utilizable] = Set[Utilizable]()

  override def getNombre: String = {
    nombre
  }

  override def getHp: Int = {
    clase.getHp
  }

  override def getDefensa: Int = {
    clase.getDefensa
  }

  override def getPeso: Double = {
    clase.getDefensa
  }
}
