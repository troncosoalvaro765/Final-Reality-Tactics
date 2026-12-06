package cl.uchile.dcc
package entities

import actions.Action
import actions.spells.{Purify, Spell}
import actions.standardActions.{Attack, Move}
import entities.AEntity
import items.Item
import items.weapons.Weapon
import map.Tile

import cl.uchile.dcc.actions.actionSystem.{Source, Target}

/** A hostile entity. It attacks with fixed attack points and can neither use weapons, potions
 * nor spells, so it can only move and attack.
 *
 * @param name   the name of the enemy.
 * @param tile   the tile where the enemy starts.
 * @param maxHp  the maximum health points.
 * @param damage the attack points; the damage it inflicts before the target's defense.
 * @param defense the defense points.
 * @param weight the weight, which is also its action bar maximum.
 */
class Enemy(override val name: String, 
            tile: Tile,
            override val maxHp: Int,
            var damage: Int, 
            var defense: Double,
            var weight: Double) extends AEntity(name, tile, maxHp, defense, weight)  with Source with Target {

  /** The action bar maximum of an enemy is just its weight. */
  def getActionBarMax: Double = weight

  var actionBar: Double = 0

  override def receivePurify(purify: Purify): Unit =
    this.setHp( -((this.getHp*0.15).asInstanceOf[Int] + purify.getCasterBonus.toInt))
    leaveMapIfDefeated()

  override def performAttack(attack: Attack, target: Target): Unit =
    checkCanAct()
    target.checkCanReceiveAction()
    target.receiveAttack(attack,damage)
}