package cl.uchile.dcc
package items.potions

import items.Item

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.{ItemAction, UsePotion}
import cl.uchile.dcc.entities.characters.Character

trait Potion extends Item {
  val name: String
  def getName: String
  def doAction(action: Action, target: Character): Unit
  
  def useOn(character: Character): Unit
}
