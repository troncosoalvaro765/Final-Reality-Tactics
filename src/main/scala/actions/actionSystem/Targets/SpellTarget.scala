package cl.uchile.dcc
package actions.actionSystem.Targets

import actions.spells.Spell

trait SpellTarget {

  def receiveSpell(s: Spell): Unit
}
