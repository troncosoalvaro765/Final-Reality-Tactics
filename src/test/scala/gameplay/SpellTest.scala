package cl.uchile.dcc
package gameplay

import actions.itemActions.UsePotion
import actions.spells.{Heal, Meteor, Purify, Thunder}
import entities.Enemy
import entities.characters.magical.{BlackMage, WhiteMage}
import entities.characters.nonMagical.Knight
import exceptions.{DefeatedEntityException, InsufficientManaException, InvalidActionException, InvalidTargetException, NoHealthException, NoMagicalWeaponException}
import items.potions.{MagicalStrength, Mana}
import items.weapons.basic.Dagger
import items.weapons.magical.{Staff, Wand}
import map.{GameMap, Tile}

import cl.uchile.dcc.TestSetup
import cl.uchile.dcc.entities.characters.MagicalCharacter
import munit.FunSuite

class SpellTest extends FunSuite with TestSetup {

  var map: GameMap = _
  var casterTile: Tile = _ // (1, 1)
  var midTile: Tile = _    // (2, 2)
  var farTile: Tile = _    // (3, 3)
  var blackMage: BlackMage = _
  var whiteMage: WhiteMage = _
  var knight: Knight = _
  var enemy: Enemy = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
    casterTile = map.getTile(1, 1).get
    midTile = map.getTile(2, 2).get
    farTile = map.getTile(3, 3).get
    blackMage = blackMageAt(casterTile)  // hp 100, mana 50 / 100
    whiteMage = whiteMageAt(casterTile)
    knight = knightAt(midTile)           // hp 100, defense 4.0
    enemy = enemyAt(farTile)             // hp 100, defense 5.0
    // Magic attack points of the staff: 20
    equipFromInventory(blackMage, new Staff("Staff", 6, 2.0, 20))
    equipFromInventory(whiteMage, new Staff("Staff", 6, 2.0, 20))
  }

  // ---------- Helpers ----------

  private def thunder(caster: BlackMage = blackMage) = new Thunder("Thunder", caster)
  private def meteor(caster: BlackMage = blackMage) = new Meteor("Meteor", caster)
  private def heal(caster: WhiteMage = whiteMage) = new Heal("Heal", caster)
  private def purify(caster: WhiteMage = whiteMage) = new Purify("Purify", caster)

  /** Makes the mage drink a Magical Strength potion (next spell +50%). */
  private def boost(mage: MagicalCharacter): Unit = {
    val potion = new MagicalStrength("Magic")
    mage.addItem(potion)
    mage.execute(new UsePotion("Use", potion), mage)
  }

  // Spell data

  test("Every spell has a name and knows its caster") {
    assertEquals(thunder().name, "Thunder")
    assertEquals(thunder().caster, blackMage: MagicalCharacter)
    assertEquals(heal().name, "Heal")
    assertEquals(heal().caster, whiteMage: MagicalCharacter)
  }

  test("Each spell has its mana cost") {
    assertEquals(thunder().manaCost, 20.0)
    assertEquals(meteor().manaCost, 50.0)
    assertEquals(heal().manaCost, 15.0)
    assertEquals(purify().manaCost, 25.0)
  }

  test("The caster bonus of each spell follows its formula") {
    assertEquals(thunder().getCasterBonus, 20.0)  // magicDamage
    assertEquals(meteor().getCasterBonus, 20.0)   // magicDamage
    assertEquals(heal().getCasterBonus, 5.0)      // magicDamage / 4
    assertEquals(purify().getCasterBonus, 10.0)   // magicDamage / 2
  }

  test("The caster bonus is zero if the caster has no weapon") {
    val unarmed = blackMageAt(casterTile, "Unarmed")
    assertEquals(thunder(unarmed).getCasterBonus, 0.0)
  }

  test("The caster bonus uses the magic points of the current weapon") {
    equipFromInventory(blackMage, new Wand("Wand", 5, 1.0, 40))
    assertEquals(thunder().getCasterBonus, 40.0)
  }

  test("The caster bonus includes the Magical Strength boost") {
    boost(blackMage)
    assertEquals(thunder().getCasterBonus, 30.0) // 20 * 1.5
  }

  // Thunder 

  test("Thunder reduces the health of the target entity by the magic damage") {
    blackMage.execute(thunder(), enemy)
    assertEquals(enemy.getHp, 80)
  }

  test("Thunder ignores the defense of the target") {
    blackMage.execute(thunder(), knight)
    assertEquals(knight.getHp, 80) // not 84
  }

  test("Thunder spends 20 mana") {
    blackMage.execute(thunder(), enemy)
    assertEquals(blackMage.getMana, 30.0)
  }

  test("performThunder casts Thunder on an entity") {
    blackMage.performThunder(enemy)
    assertEquals(enemy.getHp, 80)
    assertEquals(blackMage.getMana, 30.0)
  }

  test("Thunder that defeats an entity leaves its health at zero and removes it from the tile") {
    val weak = enemyAt(farTile, "Weak", maxHp = 15)
    blackMage.execute(thunder(), weak)
    assertEquals(weak.getHp, 0)
    assert(weak.isDefeated)
    assert(!farTile.getEntities.contains(weak))
  }

  test("A black mage can cast Thunder until the mana runs out") {
    blackMage.execute(thunder(), enemy)
    blackMage.execute(thunder(), enemy)
    assertEquals(blackMage.getMana, 10.0)
    intercept[InsufficientManaException] {
      blackMage.execute(thunder(), enemy)
    }
    assertEquals(enemy.getHp, 60)
  }

  test("Thunder cannot be aimed at a tile") {
    intercept[InvalidTargetException] {
      blackMage.execute(thunder(), farTile)
    }
    assertEquals(blackMage.getMana, 50.0)
  }

  // Meteor 

  test("Meteor reduces the health of every entity on the target tile") {
    val otherEnemy = enemyAt(midTile, "Other")
    blackMage.execute(meteor(), midTile)
    assertEquals(knight.getHp, 80)
    assertEquals(otherEnemy.getHp, 80)
  }

  test("Meteor does not affect entities on other tiles") {
    blackMage.execute(meteor(), midTile)
    assertEquals(enemy.getHp, 100)
    assertEquals(blackMage.getHp, 100)
  }

  test("Meteor spends 50 mana") {
    blackMage.execute(meteor(), midTile)
    assertEquals(blackMage.getMana, 0.0)
  }

  test("Meteor can be cast with exactly the mana it costs") {
    assertEquals(blackMage.getMana, 50.0)
    blackMage.execute(meteor(), midTile)
    assertEquals(knight.getHp, 80)
  }

  test("Meteor cannot be cast with one point of mana less than its cost") {
    blackMage.setMana(-1)
    intercept[InsufficientManaException] {
      blackMage.execute(meteor(), midTile)
    }
    assertEquals(knight.getHp, 100)
    assertEquals(blackMage.getMana, 49.0)
  }

  test("Meteor defeats the weak entities of the tile and keeps the others") {
    val weak = enemyAt(midTile, "Weak", maxHp = 10)
    val alsoWeak = enemyAt(midTile, "AlsoWeak", maxHp = 20)
    blackMage.execute(meteor(), midTile)
    assert(weak.isDefeated)
    assert(alsoWeak.isDefeated)
    assert(!knight.isDefeated)
    assertEquals(midTile.getEntities.toSet, Set[entities.Entity](knight))
  }

  test("Meteor also hits the caster if it stands on the target tile") {
    val tileOfCaster = blackMage.getCurrentTile
    blackMage.execute(meteor(), tileOfCaster)
    assertEquals(blackMage.getHp, 80)
  }

  test("Meteor on an empty tile does nothing but still spends the mana") {
    val empty = map.getTile(3, 1).get
    blackMage.execute(meteor(), empty)
    assertEquals(blackMage.getMana, 0.0)
    assertEquals(knight.getHp, 100)
    assertEquals(enemy.getHp, 100)
  }

  test("Meteor can also be aimed at a single entity") {
    blackMage.execute(meteor(), enemy)
    assertEquals(enemy.getHp, 80)
  }

  test("performMeteor casts Meteor on a tile") {
    blackMage.performMeteor(midTile)
    assertEquals(knight.getHp, 80)
    assertEquals(blackMage.getMana, 0.0)
  }

  // Heal

  test("Heal restores 20% of the maximum health plus a quarter of the magic damage") {
    knight.setHp(-50)
    whiteMage.execute(heal(), knight)
    assertEquals(knight.getHp, 75) // 50 + 20 + 20 / 4
  }

  test("Heal never raises the health above the maximum") {
    knight.setHp(-5)
    whiteMage.execute(heal(), knight)
    assertEquals(knight.getHp, 100)
  }

  test("Heal spends 15 mana, even if the target was not hurt") {
    whiteMage.execute(heal(), knight)
    assertEquals(knight.getHp, 100)
    assertEquals(whiteMage.getMana, 35.0)
  }

  test("A white mage can heal itself") {
    whiteMage.setHp(-60)
    whiteMage.execute(heal(), whiteMage)
    assertEquals(whiteMage.getHp, 65)
  }

  test("performHeal casts Heal on a character") {
    knight.setHp(-50)
    whiteMage.performHeal(knight)
    assertEquals(knight.getHp, 75)
    assertEquals(whiteMage.getMana, 35.0)
  }

  test("Heal cannot be aimed at an enemy") {
    enemy.setHp(-50)
    intercept[InvalidTargetException] {
      whiteMage.execute(heal(), enemy)
    }
    assertEquals(enemy.getHp, 50)
    assertEquals(whiteMage.getMana, 50.0)
  }

  test("Heal cannot be aimed at a tile") {
    intercept[InvalidTargetException] {
      whiteMage.execute(heal(), midTile)
    }
    assertEquals(whiteMage.getMana, 50.0)
  }

  test("Heal cannot be aimed at a defeated character") {
    knight.setHp(-100)
    intercept[DefeatedEntityException] {
      whiteMage.execute(heal(), knight)
    }
    assertEquals(knight.getHp, 0)
    assertEquals(whiteMage.getMana, 50.0)
  }

  // Purify

  test("Purify reduces 15% of the current health plus half the magic damage") {
    whiteMage.execute(purify(), enemy)
    assertEquals(enemy.getHp, 75) // 100 - (15 + 20 / 2)
  }

  test("Purify rounds the 15% of the current health down") {
    enemy.setHp(-10) // 90 hp, 15% = 13.5
    whiteMage.execute(purify(), enemy)
    assertEquals(enemy.getHp, 67) // 90 - (13 + 10)
  }

  test("Purify spends 25 mana") {
    whiteMage.execute(purify(), enemy)
    assertEquals(whiteMage.getMana, 25.0)
  }

  test("Purify that defeats an enemy removes it from the tile") {
    val weak = enemyAt(farTile, "Weak", maxHp = 10)
    whiteMage.execute(purify(), weak)
    assertEquals(weak.getHp, 0)
    assert(weak.isDefeated)
    assert(!farTile.getEntities.contains(weak))
  }

  test("performPurify casts Purify on an enemy") {
    whiteMage.performPurify(enemy)
    assertEquals(enemy.getHp, 75)
  }

  test("Purify cannot be aimed at a character") {
    intercept[InvalidTargetException] {
      whiteMage.execute(purify(), knight)
    }
    assertEquals(knight.getHp, 100)
    assertEquals(whiteMage.getMana, 50.0)
  }

  test("Purify cannot be aimed at a tile") {
    intercept[InvalidTargetException] {
      whiteMage.execute(purify(), farTile)
    }
    assertEquals(whiteMage.getMana, 50.0)
  }

  test("Purify cannot be aimed at a defeated enemy") {
    enemy.setHp(-100)
    intercept[DefeatedEntityException] {
      whiteMage.execute(purify(), enemy)
    }
    assertEquals(whiteMage.getMana, 50.0)
  }

  // Requirements to cast

  test("A mage without a weapon cannot cast and loses nothing") {
    val unarmed = blackMageAt(casterTile, "Unarmed")
    intercept[NoMagicalWeaponException] {
      unarmed.execute(thunder(unarmed), enemy)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(unarmed.getMana, 50.0)
  }

  test("A mage with a non-magical weapon cannot cast") {
    val dagger = new Dagger("Dagger", 8, 1.0)
    equipFromInventory(blackMage, dagger)
    intercept[NoMagicalWeaponException] {
      blackMage.execute(thunder(), enemy)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(blackMage.getMana, 50.0)
  }

  test("A mage with not enough mana cannot cast and loses nothing") {
    blackMage.setMana(-40) // 10 left, Thunder costs 20
    intercept[InsufficientManaException] {
      blackMage.execute(thunder(), enemy)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(blackMage.getMana, 10.0)
  }

  test("A defeated mage cannot cast") {
    blackMage.setHp(-100)
    intercept[NoHealthException] {
      blackMage.execute(thunder(), enemy)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(blackMage.getMana, 50.0)
  }

  test("A mage cannot cast a spell that belongs to another mage") {
    val other = blackMageAt(casterTile, "Other")
    equipFromInventory(other, new Staff("Staff", 6, 2.0, 20))
    intercept[InvalidActionException] {
      blackMage.execute(thunder(other), enemy)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(blackMage.getMana, 50.0)
    assertEquals(other.getMana, 50.0)
  }

  test("A mage cannot cast the spells of the other kind of magic") {
    intercept[InvalidActionException] {
      whiteMage.execute(thunder(), enemy)
    }
    intercept[InvalidActionException] {
      blackMage.execute(heal(), knight)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(knight.getHp, 100)
  }

  test("Non-magical characters and enemies cannot cast spells") {
    intercept[InvalidActionException] {
      knight.execute(thunder(), enemy)
    }
    intercept[InvalidActionException] {
      enemy.execute(heal(), knight)
    }
    assertEquals(enemy.getHp, 100)
    assertEquals(knight.getHp, 100)
  }

  // Mana potion and spells

  test("A mana potion makes a mage able to cast again") {
    blackMage.setMana(-40) // 10 left
    val potion = new Mana("Mana")
    blackMage.addItem(potion)
    blackMage.execute(new UsePotion("Use", potion), blackMage) // +30
    blackMage.execute(thunder(), enemy)
    assertEquals(blackMage.getMana, 20.0)
    assertEquals(enemy.getHp, 80)
  }

  // Magical Strength

  test("Magical Strength raises the damage of the next spell by 50%") {
    boost(blackMage)
    blackMage.execute(thunder(), enemy)
    assertEquals(enemy.getHp, 70) // 100 - 30
  }

  test("Magical Strength is lost after one spell") {
    boost(blackMage)
    blackMage.execute(thunder(), enemy)
    assertEquals(blackMage.getSpellMultiplier, 1.0)
    blackMage.execute(thunder(), enemy)
    assertEquals(enemy.getHp, 50) // 100 - 30 - 20
  }

  test("Magical Strength also boosts Meteor") {
    boost(blackMage)
    blackMage.execute(meteor(), midTile)
    assertEquals(knight.getHp, 70)
  }

  test("Magical Strength also boosts Heal, using the boosted magic damage") {
    boost(whiteMage)
    knight.setHp(-50)
    whiteMage.execute(heal(), knight)
    assertEquals(knight.getHp, 77) // 50 + floor(20 + 30 / 4)
  }

  test("Magical Strength also boosts Purify") {
    boost(whiteMage)
    whiteMage.execute(purify(), enemy)
    assertEquals(enemy.getHp, 70) // 100 - (15 + 30 / 2)
  }

  test("A failed spell does not use up Magical Strength") {
    boost(blackMage)
    blackMage.setMana(-40) // 10 left, Thunder costs 20
    intercept[InsufficientManaException] {
      blackMage.execute(thunder(), enemy)
    }
    assertEquals(blackMage.getSpellMultiplier, 1.5)
    blackMage.setMana(40)
    blackMage.execute(thunder(), enemy)
    assertEquals(enemy.getHp, 70)
  }

  test("A spell aimed at an invalid target does not use up Magical Strength") {
    boost(whiteMage)
    intercept[InvalidTargetException] {
      whiteMage.execute(heal(), enemy)
    }
    assertEquals(whiteMage.getSpellMultiplier, 1.5)
  }
}