package cl.uchile.dcc
package TestDoubles

import cl.uchile.dcc.controller.observer.BaseSubject

// SimpleSubject exists because BaseSubject has a protected constructor, 
// so a test can't write new BaseSubject. This empty subclass lets PlayerObserverTest
// check attach, detach and notifyObservers directly.

/** BaseSubject has a protected constructor, so the tests need a concrete subclass. */
class SimpleSubject extends BaseSubject