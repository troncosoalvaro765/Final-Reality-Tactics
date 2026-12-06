package cl.uchile.dcc
package controller

import cl.uchile.dcc.entities.Entity

import scala.collection.mutable.ArrayBuffer

/** Decides which unit acts next, following the action bar rules of the game.
 *
 * The scheduler keeps no copy of the action bars: it reads them from the entities, so its
 * answers are always up to date. A unit is ready when its action bar reaches its maximum.
 *
 * It never changes the order by itself: the controller asks for the next unit and, once the
 * turn is over, tells the scheduler to empty that unit's bar. Defeated entities are ignored
 * even if they are still registered.
 *
 *
 *
 * @param initialEntities the units that take part in the combat from the start.
 */
class TurnScheduler(initialEntities: Seq[Entity] = Seq()) {

  // ArrayBuffer keeps insertion order, which is used to break ties deterministically
  private val entities: ArrayBuffer[Entity] = ArrayBuffer.from(initialEntities)

  /** The units registered in the scheduler (a copy, so callers can't modify the internal list). */
  def getEntityList: Seq[Entity] = entities.toSeq

  /** Registers a unit in the combat. Registering the same unit twice has no effect. */
  def addEntity(entity: Entity): Unit =
    if (!entities.contains(entity)) entities += entity

  /** Removes a unit from the combat, for example when it is defeated. */
  def removeEntity(entity: Entity): Unit =
    entities -= entity

  /** The maximum of the action bar of the unit. */
  def getActionBarMax(entity: Entity): Double = entity.getActionBarMax

  /** How much the action bar of the unit exceeds its maximum (negative if it is not full). */
  // Suggested by Claude since the previous implementation was inconsistent
  def getSurplus(entity: Entity): Double =
    entity.getActionBar - entity.getActionBarMax

  /** True if the action bar of the unit is full. */
  def isActionBarCompleted(entity: Entity): Boolean =
    getSurplus(entity) >= 0.0

  /** The living units with a full action bar, the one with the largest surplus first.
   *
   * Units with the same surplus keep the order in which they were registered.
   */
  def getReadyEntities: Seq[Entity] =
    entities
      .filter(e => !e.isDefeated && isActionBarCompleted(e))
      .sortBy(e => -getSurplus(e)) // sortBy is stable
      .toSeq

  /** The unit that should act now, or None if no unit has a full action bar. */
  def getCurrentEntity: Option[Entity] =
    getReadyEntities.headOption

  /** Raises the action bar of every living unit by k at the same time.
   *
   * @param k the amount to add, must be positive.
   * @throws IllegalArgumentException if `k` is not positive.
   */
  def raiseActionBarsBy(k: Double): Unit = {
    if (k <= 0) throw new IllegalArgumentException("k must be positive")
    entities.filter(!_.isDefeated).foreach(_.raiseActionBar(k))
  }

  /** Returns the unit that gets the next turn.
   *
   * If some unit is already ready (it was left over from a previous round), it is returned
   * without touching the bars. Otherwise all the bars are raised by k, repeatedly, until
   * at least one unit is ready.
   *
   * @param k the amount added to every bar on each step, must be positive.
   * @throws IllegalStateException if there is no living unit to give the turn to.
   */
  def nextEntity(k: Double): Entity = {
    if (entities.forall(_.isDefeated))
      throw new IllegalStateException("There are no living units in the scheduler")
    while (getReadyEntities.isEmpty) raiseActionBarsBy(k)
    getReadyEntities.head
  }

  /** Empties the action bar of the unit, after it has finished its turn. */
  def resetActionBar(entity: Entity): Unit =
    entity.resetActionBar
}