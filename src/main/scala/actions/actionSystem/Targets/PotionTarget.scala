package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.actionSystem.Target

import cl.uchile.dcc.actions.itemActions.UsePotion
import cl.uchile.dcc.items.potions.Potion

trait PotionTarget extends Target {
  def receivePotion(p: UsePotion): Unit
}
