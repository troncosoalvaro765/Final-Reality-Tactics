package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.spells.Spell

import cl.uchile.dcc.actions.actionSystem.Target

trait SpellTarget extends Target {

  def receiveSpell(s: Spell): Unit
}
