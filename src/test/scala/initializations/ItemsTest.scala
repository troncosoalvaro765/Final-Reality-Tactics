package cl.uchile.dcc
package initializations

import actions.itemActions.{EquipWeapon, UsePotion}
import entities.characters.Character
import entities.characters.magical.{BlackMage, WhiteMage}
import entities.characters.nonMagical.{Archer, Knight}
import exceptions.{InvalidActionException, InvalidPotionException, InvalidTargetException,
  ItemNotInInventoryException, NoHealthException}
import items.Item
import items.potions.{APotion, Healing, MagicalStrength, Mana, Potion, Strength}
import items.weapons.Weapon
import items.weapons.basic.{Bow, Dagger, Sword}
import items.weapons.magical.{Staff, Wand}
import map.{GameMap, Tile}
import cl.uchile.dcc.TestSetup

import munit.FunSuite

class ItemsTest extends FunSuite with TestSetup {

  var map: GameMap = _
  var tile: Tile = _
  var knight: Knight = _
  var archer: Archer = _
  var blackMage: BlackMage = _
  var whiteMage: WhiteMage = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
    tile = map.getTile(1, 1).get
    knight = knightAt(tile)             // hp 100, defense 4.0
    archer = archerAt(tile)
    blackMage = blackMageAt(tile)       // hp 100, mana 50 / 100
    whiteMage = whiteMageAt(tile)
  }

  /** Gives the potion to the character and makes it consume the potion through the action system. */
  private def drink(character: Character, potion: Potion): Unit = {
    character.addItem(potion)
    character.execute(new UsePotion("Use", potion), character)
  }

  // Items 

  test("An item has a name") {
    val item: Item = new Healing("Small potion")
    assertEquals(item.name, "Small potion")
    assertEquals(item.getName, "Small potion")
    assertEquals(new Sword("Excalibur", 30, 2.0).getName, "Excalibur")
  }

  // Weapons 

  test("A common weapon has a name, attack points and weight") {
    val weapons: Seq[Weapon] =
      Seq(new Sword("Sword", 30, 2.5), new Dagger("Sword", 30, 2.5), new Bow("Sword", 30, 2.5))
    for (weapon <- weapons) {
      assertEquals(weapon.getName, "Sword")
      assertEquals(weapon.getDamage, 30)
      assertEquals(weapon.getWeight, 2.5)
    }
  }

  test("A common weapon is not magical and has no magic attack points") {
    val weapons: Seq[Weapon] =
      Seq(new Sword("Sword", 30, 2.5), new Dagger("Dagger", 10, 1.0), new Bow("Bow", 20, 3.0))
    for (weapon <- weapons) {
      assert(!weapon.isMagical)
      assertEquals(weapon.getMagicDamage, 0)
    }
  }

  test("A magical weapon has attack points, magic attack points and weight") {
    val weapons: Seq[Weapon] =
      Seq(new Wand("Weapon", 5, 1.5, 25), new Staff("Weapon", 5, 1.5, 25))
    for (weapon <- weapons) {
      assertEquals(weapon.getName, "Weapon")
      assertEquals(weapon.getDamage, 5)
      assertEquals(weapon.getWeight, 1.5)
      assertEquals(weapon.getMagicDamage, 25)
    }
  }

  test("A magical weapon is magical") {
    assert(new Wand("Wand", 5, 1.5, 25).isMagical)
    assert(new Staff("Staff", 5, 1.5, 25).isMagical)
  }

  test("A weapon starts without an owner") {
    val weapons: Seq[Weapon] = Seq(new Sword("Sword", 30, 2.0), new Staff("Staff", 5, 1.5, 25))
    for (weapon <- weapons)
      assertEquals(weapon.getOwner, None)
  }

  test("setOwner assigns the owner of the weapon") {
    val sword = new Sword("Sword", 30, 2.0)
    sword.setOwner(knight)
    assertEquals(sword.getOwner, Some(knight))
  }

  test("Each type of weapon is delivered to the matching equip method of the character") {
    val bow = new Bow("Bow", 20, 3.0)
    val wand = new Wand("Wand", 5, 1.0, 15)
    val staff = new Staff("Staff", 6, 1.0, 20)
    val dagger = new Dagger("Dagger", 8, 1.0)
    // Each pair is allowed for the character, so equipping works only if the dispatch is right
    equipFromInventory(knight, bow)
    assertEquals(knight.getWeapon, Some(bow))
    equipFromInventory(archer, wand)
    assertEquals(archer.getWeapon, Some(wand))
    equipFromInventory(blackMage, staff)
    assertEquals(blackMage.getWeapon, Some(staff))
    equipFromInventory(blackMage, dagger)
    assertEquals(blackMage.getWeapon, Some(dagger))
  }

  // Item actions

  test("Item actions know their item and have a name") {
    val sword = new Sword("Sword", 30, 2.0)
    val potion = new Healing("Potion")
    val equip = new EquipWeapon("Equip", sword)
    val use = new UsePotion("Use", potion)
    assertEquals(equip.name, "Equip")
    assertEquals(equip.item, sword: Item)
    assertEquals(equip.weapon, sword)
    assertEquals(use.name, "Use")
    assertEquals(use.item, potion: Item)
    assertEquals(use.potion, potion)
  }

  // Healing potion 

  test("A healing potion restores 20% of the maximum health") {
    knight.setHp(-50)
    drink(knight, new Healing("Healing"))
    assertEquals(knight.getHp, 70) // 50 + 20% of 100
  }

  test("A healing potion rounds the restored health down") {
    val character = knightAt(tile, maxHp = 12)
    character.setHp(-10)
    drink(character, new Healing("Healing"))
    assertEquals(character.getHp, 4) // 2 + floor(2.4)
  }

  test("A healing potion never raises the health above the maximum") {
    knight.setHp(-5)
    drink(knight, new Healing("Healing"))
    assertEquals(knight.getHp, 100)
  }

  test("A healing potion is consumed even if the health was already full") {
    val potion = new Healing("Healing")
    drink(knight, potion)
    assertEquals(knight.getHp, 100)
    assert(!knight.hasItem(potion))
  }

  test("Mages can drink a healing potion") {
    whiteMage.setHp(-50)
    drink(whiteMage, new Healing("Healing"))
    assertEquals(whiteMage.getHp, 70)
  }

  // Strength potion 

  test("A strength potion raises the defense by 15%") {
    drink(knight, new Strength("Strength"))
    assertEqualsDouble(knight.getDefense, 4.6, 0.0001) // 4.0 + 15%
  }

  test("Strength potions stack, each one adding 15% of the current defense") {
    drink(knight, new Strength("Strength 1"))
    drink(knight, new Strength("Strength 2"))
    assertEqualsDouble(knight.getDefense, 5.29, 0.0001) // 4.0 * 1.15 * 1.15
  }

  test("A strength potion reduces the damage of the next attacks") {
    val attacker = enemyAt(map.getTile(3, 3).get, damage = 20)
    drink(knight, new Strength("Strength"))
    attacker.execute(new actions.standardActions.Attack("Attack"), knight)
    assertEquals(knight.getHp, 85) // 20 - 4.6 = 15.4, truncated to 15
  }

  test("Mages can drink a strength potion") {
    drink(blackMage, new Strength("Strength"))
    assertEqualsDouble(blackMage.getDefense, 3.45, 0.0001)
  }

  // Mana potion

  test("A mana potion restores 30% of the maximum mana") {
    assertEquals(blackMage.getMana, 50.0)
    drink(blackMage, new Mana("Mana"))
    assertEquals(blackMage.getMana, 80.0)
  }

  test("A mana potion never raises the mana above the maximum") {
    blackMage.setMana(40) // 90
    drink(blackMage, new Mana("Mana"))
    assertEquals(blackMage.getMana, 100.0)
  }

  test("A mana potion has a restore fraction of 30%") {
    assertEquals(new Mana("Mana").restoreFraction, 0.3)
  }

  test("A mana potion is consumed by a mage") {
    val potion = new Mana("Mana")
    drink(whiteMage, potion)
    assert(!whiteMage.hasItem(potion))
  }

  test("A non-magical character cannot drink a mana potion and the potion is not consumed") {
    val potion = new Mana("Mana")
    knight.addItem(potion)
    intercept[InvalidPotionException] {
      knight.execute(new UsePotion("Use", potion), knight)
    }
    assert(knight.hasItem(potion))
  }

  // Magical strength potion

  test("The spell multiplier is 1.0 until a magical strength potion is drunk") {
    assertEquals(blackMage.getSpellMultiplier, 1.0)
  }

  test("A magical strength potion raises the next spell's damage by 50%") {
    assertEquals(new MagicalStrength("Magic").multiplier, 1.5)
    drink(blackMage, new MagicalStrength("Magic"))
    assertEquals(blackMage.getSpellMultiplier, 1.5)
  }

  test("Drinking a second magical strength potion does not stack the effect") {
    drink(whiteMage, new MagicalStrength("Magic 1"))
    drink(whiteMage, new MagicalStrength("Magic 2"))
    assertEquals(whiteMage.getSpellMultiplier, 1.5)
  }

  test("A non-magical character cannot drink a magical strength potion and keeps it") {
    val potion = new MagicalStrength("Magic")
    knight.addItem(potion)
    intercept[InvalidPotionException] {
      knight.execute(new UsePotion("Use", potion), knight)
    }
    assert(knight.hasItem(potion))
  }

  // Using potions: common rules 

  test("A consumed potion leaves the inventory") {
    val potion = new Healing("Healing")
    knight.addItem(potion)
    knight.execute(new UsePotion("Use", potion), knight)
    assert(!knight.hasItem(potion))
  }

  test("A potion cannot be consumed twice") {
    val potion = new Healing("Healing")
    drink(knight, potion)
    intercept[ItemNotInInventoryException] {
      knight.execute(new UsePotion("Use", potion), knight)
    }
  }

  test("A potion that is not in the inventory cannot be consumed and has no effect") {
    knight.setHp(-50)
    intercept[ItemNotInInventoryException] {
      knight.execute(new UsePotion("Use", new Healing("Healing")), knight)
    }
    assertEquals(knight.getHp, 50)
  }

  test("A potion from another character's inventory cannot be consumed") {
    val potion = new Healing("Healing")
    archer.addItem(potion)
    knight.setHp(-50)
    intercept[ItemNotInInventoryException] {
      knight.execute(new UsePotion("Use", potion), knight)
    }
    assertEquals(knight.getHp, 50)
    assert(archer.hasItem(potion))
  }

  test("A defeated character cannot consume a potion and keeps it") {
    val potion = new Healing("Healing")
    knight.addItem(potion)
    knight.setHp(-100)
    intercept[NoHealthException] {
      knight.execute(new UsePotion("Use", potion), knight)
    }
    assertEquals(knight.getHp, 0)
    assert(knight.hasItem(potion))
  }

  test("An enemy cannot consume potions") {
    val enemy = enemyAt(map.getTile(3, 3).get)
    intercept[InvalidActionException] {
      enemy.execute(new UsePotion("Use", new Healing("Healing")), enemy)
    }
  }

  test("An enemy cannot be the target of a potion") {
    val potion = new Healing("Healing")
    val enemy = enemyAt(map.getTile(3, 3).get)
    knight.addItem(potion)
    intercept[InvalidTargetException] {
      knight.execute(new UsePotion("Use", potion), enemy)
    }
    assert(knight.hasItem(potion))
  }

  test("A tile cannot be the target of a potion") {
    val potion = new Healing("Healing")
    knight.addItem(potion)
    intercept[InvalidTargetException] {
      knight.execute(new UsePotion("Use", potion), tile)
    }
    assert(knight.hasItem(potion))
  }
  
}