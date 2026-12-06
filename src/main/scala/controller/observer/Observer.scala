package cl.uchile.dcc
package controller.observer

/** Receives notifications from the [[Subject]]s it is attached to.
 *
 * In this project the game controller observes the players to learn when one is defeated.
 */
trait Observer {

  /** Called by a subject when it has something to report.
   *
   * @param subject  the subject that sent the notification.
   * @param response the content of the notification.
   */
  def update(subject: Subject, response: Any): Unit
}
