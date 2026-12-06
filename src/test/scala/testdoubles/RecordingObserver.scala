package cl.uchile.dcc
package testdoubles

import controller.observer.{Observer, Subject}

import scala.collection.mutable.ArrayBuffer

// RecordingObserver is a spy for the Observer pattern. It stores every (subject, message) it receives, 
// so tests can assert who was notified, with what, and how many times. 
// This is how we check that a defeated Player notifies only once, and that a detached observer hears nothing.

/** An observer that keeps every notification it receives. */
class RecordingObserver extends Observer {
  val received: ArrayBuffer[(Subject, Any)] = ArrayBuffer()

  override def update(subject: Subject, response: Any): Unit =
    received += ((subject, response))
}