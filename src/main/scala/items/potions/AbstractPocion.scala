package cl.uchile.dcc
package items.potions

import items.Item

abstract class AbstractPocion(val name: String) extends Item(name) {
  // Aquí irán los métodos que compartan todas las pociones sin importar su tipo
}
