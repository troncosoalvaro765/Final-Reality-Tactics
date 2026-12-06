package cl.uchile.dcc
package controller.observer

import controller.observer.Observer

/** Something that observers can follow: it tells them when something happens. */
trait Subject {

  /** Starts sending notifications to the observer. */
  def attach(observer: Observer): Unit

  /** Stops sending notifications to the observer. */
  def detach(observer: Observer): Unit

  /** Sends the notification to every attached observer. */
  def notifyObservers(notification: Any): Unit
}
