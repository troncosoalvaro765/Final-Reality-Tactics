package cl.uchile.dcc
package gameplay

import actions.Action
import actions.actionSystem.Target
import actions.itemActions.{EquipWeapon, ItemAction, UsePotion}
import actions.spells.{Heal, Meteor, Purify, Spell, Thunder}
import actions.standardActions.{Attack, Move}
import entities.Enemy
import entities.characters.magical.{BlackMage, WhiteMage}
import entities.characters.nonMagical.Knight
import exceptions.{InvalidActionException, InvalidTargetException}
import items.potions.Healing
import items.weapons.basic.Sword
import items.weapons.magical.Staff
import map.{GameMap, Tile}
import cl.uchile.dcc.TestSetup
import testdoubles.{PlainSource, ProbeSource, ProbeTarget}

import munit.FunSuite

class ActionSystemTest extends FunSuite with TestSetup {

  var map: GameMap = _
  var tile: Tile = _
  var knight: Knight = _
  var blackMage: BlackMage = _
  var whiteMage: WhiteMage = _
  var enemy: Enemy = _
  var probe: ProbeTarget = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
    tile = map.getTile(1, 1).get
    knight = knightAt(tile)                          // hp 100, defense 4.0
    blackMage = blackMageAt(map.getTile(2, 2).get)   // mana 50 / 100
    whiteMage = whiteMageAt(map.getTile(2, 2).get)
    enemy = enemyAt(map.getTile(3, 3).get)           // attack 20, defense 5.0
    equipFromInventory(knight, new Sword("Sword", 30, 2.0))
    equipFromInventory(blackMage, new Staff("Staff", 6, 2.0, 20))
    equipFromInventory(whiteMage, new Staff("Staff", 6, 2.0, 20))
    probe = new ProbeTarget
  }

  // Helpers

  private def thunder = new Thunder("Thunder", blackMage)
  private def meteor = new Meteor("Meteor", blackMage)
  private def heal = new Heal("Heal", whiteMage)
  private def purify = new Purify("Purify", whiteMage)

  /** One action of every kind, to try them all against a source or a target. */
  private def everyAction: Seq[Action] = Seq(
    new Attack("Attack"),
    new Move("Move", knight),
    new UsePotion("Use", new Healing("Healing")),
    new EquipWeapon("Equip", new Sword("Sword", 10, 1.0)),
    thunder, meteor, heal, purify
  )

  // Actions

  test("Every action has a name") {
    assertEquals(new Attack("Hit").name, "Hit")
    assertEquals(new Move("Dash", knight).name, "Dash")
    assertEquals(new UsePotion("Drink", new Healing("Healing")).name, "Drink")
    assertEquals(new EquipWeapon("Wield", new Sword("Sword", 10, 1.0)).name, "Wield")
    assertEquals(thunder.name, "Thunder")
  }

  test("A move knows the entity that moves") {
    assertEquals(new Move("Move", knight).entity, knight: entities.Entity)
  }

  test("An action that defines no behavior does nothing when executed") {
    val noop = new Action { val name = "Noop" }
    val source = new ProbeSource("Probe")
    noop.execute(source, probe)
    assert(source.calls.isEmpty)
    assert(probe.received.isEmpty)
  }

  // Source.execute

  test("A source executes an action that is in its possible actions") {
    val source = new ProbeSource("Probe", classOf[Attack])
    source.execute(new Attack("Attack"), probe)
    assertEquals(source.calls.toList, List("attack"))
  }

  test("A source refuses an action that is not in its possible actions") {
    val source = new ProbeSource("Probe", classOf[Attack])
    val e = intercept[InvalidActionException] {
      source.execute(new Move("Move", knight), probe)
    }
    assert(e.getMessage.contains("Probe"))
    assert(source.calls.isEmpty)
    assert(probe.received.isEmpty)
  }

  test("A source with no possible actions refuses every action") {
    val source = new ProbeSource("Probe")
    for (action <- everyAction)
      intercept[InvalidActionException] {
        source.execute(action, probe)
      }
    assert(source.calls.isEmpty)
  }

  test("A possible action also allows its subclasses") {
    val items = new ProbeSource("Probe", classOf[ItemAction])
    items.execute(new UsePotion("Use", new Healing("Healing")), probe)
    items.execute(new EquipWeapon("Equip", new Sword("Sword", 10, 1.0)), probe)
    assertEquals(items.calls.toList, List("potion", "equip"))

    val spells = new ProbeSource("Probe", classOf[Spell])
    spells.execute(thunder, probe)
    spells.execute(heal, probe)
    assertEquals(spells.calls.toList, List("spell", "spell"))
  }

  test("A possible action does not allow actions of another family") {
    val items = new ProbeSource("Probe", classOf[ItemAction])
    intercept[InvalidActionException] { items.execute(new Attack("Attack"), probe) }
    intercept[InvalidActionException] { items.execute(thunder, probe) }
    assert(items.calls.isEmpty)
  }

  test("Each kind of action reaches its own perform method") {
    val all = new ProbeSource("Probe", classOf[Attack], classOf[Move], classOf[UsePotion],
      classOf[EquipWeapon], classOf[Spell])
    for (action <- everyAction)
      all.execute(action, probe)
    assertEquals(all.calls.toList,
      List("attack", "move", "potion", "equip", "spell", "spell", "spell", "spell"))
  }

  test("A source that does not override the perform methods rejects the action it was allowed") {
    val plain = new PlainSource("Plain", classOf[Attack], classOf[Move], classOf[UsePotion],
      classOf[EquipWeapon], classOf[Spell])
    for (action <- everyAction) {
      val e = intercept[InvalidActionException] {
        plain.execute(action, probe)
      }
      assert(e.getMessage.contains("Plain"), action.name)
    }
    assert(probe.received.isEmpty)
  }

  test("The source name is available") {
    assertEquals(new PlainSource("Plain").name, "Plain")
  }

  // Entities as sources

  test("An enemy can only execute moves and attacks") {
    enemy.execute(new Attack("Attack"), probe)
    enemy.execute(new Move("Move", enemy), probe)
    assertEquals(probe.received.toList, List("attack:20", "move"))
    for (action <- Seq(new UsePotion("Use", new Healing("Healing")),
      new EquipWeapon("Equip", new Sword("Sword", 10, 1.0)), thunder, heal))
      intercept[InvalidActionException] {
        enemy.execute(action, probe)
      }
    assertEquals(probe.received.size, 2)
  }

  test("A non-magical character cannot execute spells") {
    for (spell <- Seq[Spell](thunder, meteor, heal, purify))
      intercept[InvalidActionException] {
        knight.execute(spell, probe)
      }
    assert(probe.received.isEmpty)
  }

  test("A black mage can only cast black spells and a white mage only white ones") {
    intercept[InvalidActionException] { blackMage.execute(heal, probe) }
    intercept[InvalidActionException] { blackMage.execute(purify, probe) }
    intercept[InvalidActionException] { whiteMage.execute(thunder, probe) }
    intercept[InvalidActionException] { whiteMage.execute(meteor, probe) }
    assert(probe.received.isEmpty)
  }

  // Double dispatch: each action reaches the matching "receive" method

  test("An attack reaches receiveAttack with the damage of the attacker") {
    enemy.execute(new Attack("Attack"), probe)
    knight.execute(new Attack("Attack"), probe)
    assertEquals(probe.received.toList, List("attack:20", "attack:30"))
  }

  test("A move reaches receiveMove") {
    knight.execute(new Move("Move", knight), probe)
    assertEquals(probe.received.toList, List("move"))
  }

  test("Equipping and using a potion reach receiveEquip and receivePotion") {
    knight.execute(new EquipWeapon("Equip", new Sword("Sword", 10, 1.0)), probe)
    knight.execute(new UsePotion("Use", new Healing("Healing")), probe)
    assertEquals(probe.received.toList, List("equip", "potion"))
  }

  test("Each spell reaches the receive method that matches its kind") {
    blackMage.setMana(50) // 100: enough for Thunder (20) and Meteor (50)
    blackMage.execute(thunder, probe)
    blackMage.execute(meteor, probe)
    whiteMage.execute(heal, probe)
    whiteMage.execute(purify, probe)
    assertEquals(probe.received.toList, List("thunder", "meteor", "heal", "purify"))
  }

  test("A spell cast on a target that accepts it spends the mana of the caster") {
    blackMage.execute(thunder, probe)
    assertEquals(blackMage.getMana, 30.0)
  }

  test("castOn delivers the spell to the matching receive method") {
    thunder.castOn(probe)
    meteor.castOn(probe)
    heal.castOn(probe)
    purify.castOn(probe)
    assertEquals(probe.received.toList, List("thunder", "meteor", "heal", "purify"))
  }

  test("receiveSpell lets the spell choose the receive method") {
    probe.receiveSpell(heal)
    probe.receiveSpell(meteor)
    assertEquals(probe.received.toList, List("heal", "meteor"))
  }

  // Target defaults

  test("A target that supports nothing rejects every action") {
    val plain = new Target {}
    val attack = new Attack("Attack")
    val e = intercept[InvalidTargetException] { plain.receiveAttack(attack, 10) }
    assert(e.getMessage.contains("Attack"))
    intercept[InvalidTargetException] { plain.receiveMove(new Move("Move", knight)) }
    intercept[InvalidTargetException] {
      plain.receivePotion(new UsePotion("Use", new Healing("Healing")))
    }
    intercept[InvalidTargetException] {
      plain.receiveEquip(new EquipWeapon("Equip", new Sword("Sword", 10, 1.0)))
    }
    intercept[InvalidTargetException] { plain.receiveThunder(thunder) }
    intercept[InvalidTargetException] { plain.receiveMeteor(meteor) }
    intercept[InvalidTargetException] { plain.receiveHeal(heal) }
    intercept[InvalidTargetException] { plain.receivePurify(purify) }
  }

  test("A target that supports nothing rejects spells delivered through receiveSpell") {
    val plain = new Target {}
    for (spell <- Seq[Spell](thunder, meteor, heal, purify))
      intercept[InvalidTargetException] {
        plain.receiveSpell(spell)
      }
  }

  test("The rejection message names the rejected action") {
    val e = intercept[InvalidTargetException] { new Target {}.receiveThunder(thunder) }
    assert(e.getMessage.contains("Thunder"))
  }

  test("A target accepts being the target of any action unless it is defeated") {
    new Target {}.checkCanReceiveAction() // does nothing by default
  }

  // Real targets

  test("A tile only accepts moves and meteors") {
    intercept[exceptions.InvalidMoveException] {
      tile.receiveMove(new Move("Move", knight))
    }

    intercept[InvalidTargetException] {
      tile.receiveAttack(new Attack("Attack"), 10)
    }
    intercept[InvalidTargetException] {
      tile.receivePotion(new UsePotion("Use", new Healing("Healing")))
    }
    intercept[InvalidTargetException] {
      tile.receiveEquip(new EquipWeapon("Equip", new Sword("Sword", 10, 1.0)))
    }
    intercept[InvalidTargetException] {
      tile.receiveThunder(thunder)
    }
    intercept[InvalidTargetException] {
      tile.receiveHeal(heal)
    }
    intercept[InvalidTargetException] {
      tile.receivePurify(purify)
    }
    tile.receiveMeteor(meteor) // no entity left on it that matters; it must not throw
  }

  test("An enemy accepts attacks, black magic and Purify, but nothing else") {
    enemy.receiveAttack(new Attack("Attack"), 25)
    enemy.receiveThunder(thunder)
    enemy.receiveMeteor(meteor)
    enemy.receivePurify(purify)
    intercept[InvalidTargetException] {
      enemy.receiveHeal(heal)
    }
    intercept[InvalidTargetException] {
      enemy.receiveMove(new Move("Move", enemy))
    }
    intercept[InvalidTargetException] {
      enemy.receivePotion(new UsePotion("Use", new Healing("Healing")))
    }
    intercept[InvalidTargetException] {
      enemy.receiveEquip(new EquipWeapon("Equip", new Sword("Sword", 10, 1.0)))
    }
  }

  test("A character accepts attacks, black magic and Heal, but not Purify or moves") {
    knight.receiveAttack(new Attack("Attack"), 25)
    knight.receiveThunder(thunder)
    knight.receiveMeteor(meteor)
    knight.receiveHeal(heal)
    intercept[InvalidTargetException] { knight.receivePurify(purify) }
    intercept[InvalidTargetException] { knight.receiveMove(new Move("Move", knight)) }
  }

  test("Only characters accept potions and weapons to equip") {
    val potion = new Healing("Healing")
    val sword = new Sword("Sword", 10, 1.0)
    knight.addItem(potion)
    knight.addItem(sword)
    knight.receivePotion(new UsePotion("Use", potion))
    knight.receiveEquip(new EquipWeapon("Equip", sword))
    assert(!knight.hasItem(potion))
    assertEquals(knight.getWeapon, Some(sword))
  }
}