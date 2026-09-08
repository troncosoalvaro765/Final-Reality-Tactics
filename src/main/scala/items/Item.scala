package cl.uchile.dcc
package items

trait Item(nombre: String) {
  def getNombre(): String =
    this.nombre
}
