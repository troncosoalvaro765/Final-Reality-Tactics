package cl.uchile.dcc
package gameplay

import actions.itemActions.{ItemAction, UsePotion}
import actions.{Action, Move}

import items.Item
import munit.FunSuite

class ActionTest extends FunSuite {
  var action: Action = new Move("dash")
  var itemAction: ItemAction = new UsePotion("drink fast")


  test("An action has a name") {
    assert(action.name == "dash")
    assert(action.name == "drink fast")
  }

  test("An itemAction has a list of items it can use") {
    assert(itemAction.getPossibleItems.isInstanceOf[Set[Item]])
  }
}
