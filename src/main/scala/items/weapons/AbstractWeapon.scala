package cl.uchile.dcc
package items.weapons

import items.Item
import entities.Character

abstract class AbstractWeapon(val name: String) extends Item(name) {
  var owner: Character = _ // Todas las armas tienen un dueño
  // Aquí irán los métodos que compartan todas las armas sin importar el tipo
}
