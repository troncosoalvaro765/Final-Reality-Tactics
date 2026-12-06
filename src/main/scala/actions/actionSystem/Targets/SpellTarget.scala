package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.spells.Spell

import cl.uchile.dcc.actions.actionSystem.Target

/** A target that supports spells: its [[Target.receiveSpell]] is mandatory. */
trait SpellTarget extends Target {

  def receiveSpell(s: Spell): Unit
}
