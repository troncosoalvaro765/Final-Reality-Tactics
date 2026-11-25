package cl.uchile.dcc
package controller.observer

// My idea is to implement an observer/subject relationship for the controller to observe
// the players and get notified when a player is defeated
trait Observer {
  def update(subject: Subject, response: Any): Unit
}
