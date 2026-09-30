package cl.uchile.dcc
package items

trait Item {
  val name: String
  def getName: String = name
}
