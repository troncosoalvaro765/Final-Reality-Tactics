package cl.uchile.dcc
package gameplay

import actions.itemActions.{ItemAction, UsePotion}
import actions.Action

import items.Item
import cl.uchile.dcc.actions.standardActions.Move
import munit.FunSuite

class ActionTest extends FunSuite {
  var action: Action = new Move("dash")
  var itemAction: ItemAction = new UsePotion("drink fast")


  test("An action has a name") {
    assert(action.name == "dash")
    assert(itemAction.name == "drink fast")
  }

  test("An itemAction has a list of items it can use") {
    assert(itemAction.getPossibleItems.isInstanceOf[Set[Item]])
  }
  
  // EF 2 tests
  
  var tileA: Tile = _
  var tileB: Tile = _
  var knight: Character = _
  var mage: MagicalCharacter = _
  var enemy: Enemy = _
  var sword: Weapon = _

  override def beforeEach(): Unit = {
    tileA = new Tile()
    tileB = new Tile()
    knight = new Knight("Arthur", 100)
    mage = new Mage("Merlin", 100, 50)
    enemy = new Enemy("Goblin", 50)
    sword = new Sword()
    knight.currentTile = tileA
  }

  test("An entity can move to an adjacent tile") {
    tileA.adjacentTiles += tileB
    knight.moveTo(tileB)
    assert(knight.currentTile == tileB)
  }

  test("An attack reduces the target's health points by the weapon's damage") {
    knight.equip(sword)
    knight.attack(enemy)
    assert(enemy.hp == 50 - sword.damage)
  }

  test("A character can equip an allowed weapon but not a forbidden one") {
    knight.equip(sword)
    assert(knight.weapon == Some(sword))

    assertThrows[InvalidWeaponException] {
      knight.equip(new Bow())
    }
    // the previous weapon is kept after the failure
    assert(knight.weapon == Some(sword))
  }

  test("Casting a spell consumes the mana cost of the spell") {
    mage.equip(new Staff())
    val healing = new Healing
    mage.cast(healing, knight)
    assert(mage.mana == 50 - healing.manaCost)
  }

  test("A failed spell does not consume mana") {
    mage.equip(new Staff())
    mage.mana = 1
    assertThrows[InsufficientManaException] {
      mage.cast(new Healing, knight)
    }
    assert(mage.mana == 1)
  }
  
}
