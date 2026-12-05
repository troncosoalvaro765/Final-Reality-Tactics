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

class Enemy(override val name: String, 
            var tile: Tile,
            override val maxHp: Int,
            var damage: Int, 
            var defense: Double,
            var weight: Double) extends AEntity(name, tile, maxHp)  with Source with Target {

  var actionBarMax: Double = weight
  var actionBar: Double = 0

  def receivePurify(purify: Purify): Unit =
    this.setHp( -(this.getHp*0.15).asInstanceOf[Int] + purify.getCasterBonus.asInstanceOf[Int])

  override def performAttack(attack: Attack, target: Target): Unit =
    checkCanAct()
    target.checkCanReceiveAction()
    target.receiveAttack(attack,damage)
  
  override def receiveAttack(attack: Attack, damage: Int): Unit =
    setHp(-damage + defense.toInt)
}