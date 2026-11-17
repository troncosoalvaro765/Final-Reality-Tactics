package cl.uchile.dcc
package controller

import controller.observer.Observer

trait Subject {
  def attach(observer: Observer): Unit
  def detach(observer: Observer): Unit
  def notifyObservers(notification: Any): Unit
}
