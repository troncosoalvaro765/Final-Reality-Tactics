package cl.uchile.dcc
package controller.observer

import scala.collection.mutable

/** Base implementation of a [[Subject]].
 *
 * It keeps its observers without duplicates and notifies them in the order they were attached.
 * The constructor is protected: it is meant to be extended, not instantiated.
 */
class BaseSubject protected extends Subject {
  private val observers: mutable.Set[Observer] =
    mutable.LinkedHashSet.empty[Observer]

  override def attach(observer: Observer): Unit =
    observers += observer

  override def detach(observer: Observer): Unit =
    observers -= observer

  override def notifyObservers(notification: Any): Unit =
    for observer <- observers do observer.update(this, notification)
}
