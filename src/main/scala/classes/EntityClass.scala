package cl.uchile.dcc
package classes

import items.Item

trait EntClass {
  // Aquí irán las cosas que pueda hacer una clase (Aún no hay nada)
  def getWeapon: Item
  def getHp: Int
  def getDefense: Int
  def getWeight: Double
}
