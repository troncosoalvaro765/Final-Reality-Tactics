package cl.uchile.dcc
package initializations

import actions.itemActions.EquipWeapon
import actions.spells.{Heal, Meteor, Purify, Thunder}
import actions.standardActions.Attack
import entities.Enemy
import entities.characters.{Character, MagicalCharacter}
import entities.characters.magical.{BlackMage, WhiteMage}
import entities.characters.nonMagical.{Archer, Knight, Thief}
import exceptions.{InvalidActionException, InvalidTargetException, InvalidWeaponException, ItemNotInInventoryException, NoHealthException}
import factories.weapons.{BowType, DaggerType, StaffType, SwordType, WandType, WeaponType}
import items.Item
import items.potions.Healing
import items.weapons.Weapon
import items.weapons.basic.{Bow, Dagger, Sword}
import items.weapons.magical.{Staff, Wand}
import map.{GameMap, Tile}

import cl.uchile.dcc.TestSetup
import munit.FunSuite

class CharacterTest extends FunSuite with TestSetup {

  var map: GameMap = _
  var tile: Tile = _
  var knight: Knight = _
  var archer: Archer = _
  var thief: Thief = _
  var blackMage: BlackMage = _
  var whiteMage: WhiteMage = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
    tile = map.getTile(1, 1).get
    knight = knightAt(tile)
    archer = archerAt(tile)
    thief = thiefAt(tile)
    blackMage = blackMageAt(tile)
    whiteMage = whiteMageAt(tile)
  }

  // Helpers

  private val weaponTypes: Seq[WeaponType] =
    Seq(SwordType, DaggerType, BowType, WandType, StaffType)

  /** Table 1 of the project statement: the weapons each class can equip. */
  private val equipTable: Map[String, Set[WeaponType]] = Map(
    "Knight"    -> Set(SwordType, DaggerType, BowType),
    "Archer"    -> Set(SwordType, BowType, WandType),
    "Thief"     -> Set(SwordType, DaggerType),
    "BlackMage" -> Set(DaggerType, WandType, StaffType),
    "WhiteMage" -> Set(BowType, WandType, StaffType)
  )

  /** Builds a fresh character of each class, since equipping changes the character. */
  private def builders: Seq[(String, () => Character)] = Seq(
    ("Knight", () => knightAt(tile)),
    ("Archer", () => archerAt(tile)),
    ("Thief", () => thiefAt(tile)),
    ("BlackMage", () => blackMageAt(tile)),
    ("WhiteMage", () => whiteMageAt(tile))
  )

  private def newWeapon(kind: WeaponType, weight: Double = 2.0): Weapon =
    kind match {
      case SwordType  => new Sword("Sword", 10, weight)
      case DaggerType => new Dagger("Dagger", 8, weight)
      case BowType    => new Bow("Bow", 9, weight)
      case WandType   => new Wand("Wand", 5, weight, 15)
      case StaffType  => new Staff("Staff", 6, weight, 20)
    }

  // Stats

  test("A character has a name") {
    assertEquals(knight.getName, "Knight")
    assertEquals(whiteMage.getName, "WhiteMage")
  }

  test("A character created without a maximum health has one health point") {
    val rookie = new Knight("Rookie", tile)
    assertEquals(rookie.getMaxHp, 1)
    assertEquals(rookie.getHp, 1)
  }

  test("A character starts with its maximum health") {
    assertEquals(knight.getMaxHp, 100)
    assertEquals(knight.getHp, 100)
    assertEquals(blackMage.getHp, blackMage.getMaxHp)
  }

  test("Each class has its own defense") {
    assertEquals(knight.getDefense, 4.0)
    assertEquals(archer.getDefense, 2.0)
    assertEquals(thief.getDefense, 3.0)
    assertEquals(blackMage.getDefense, 3.0)
    assertEquals(whiteMage.getDefense, 2.0)
  }

  test("Each class has its own weight") {
    assertEquals(knight.getWeight, 5.0)
    assertEquals(archer.getWeight, 3.0)
    assertEquals(thief.getWeight, 2.0)
    assertEquals(blackMage.getWeight, 3.0)
    assertEquals(whiteMage.getWeight, 2.0)
  }

  test("Only the mages are magical characters") {
    for ((className, make) <- builders)
      assertEquals(make().isInstanceOf[MagicalCharacter], className.endsWith("Mage"), className)
  }

  // Mana

  test("A mage has a maximum mana and starts with half of it") {
    assertEquals(blackMage.getMaxMana, 100.0)
    assertEquals(blackMage.getMana, 50.0)
    assertEquals(whiteMage.getMaxMana, 100.0)
    assertEquals(whiteMage.getMana, 50.0)
  }

  test("setMana changes the mana by a signed amount") {
    blackMage.setMana(20)
    assertEquals(blackMage.getMana, 70.0)
    blackMage.setMana(-30)
    assertEquals(blackMage.getMana, 40.0)
  }

  test("Mana never goes above the maximum") {
    blackMage.setMana(1000)
    assertEquals(blackMage.getMana, 100.0)
  }

  test("Mana never goes below zero") {
    blackMage.setMana(-1000)
    assertEquals(blackMage.getMana, 0.0)
  }

  // Table 1: equippable weapons

  test("Every class can equip exactly the weapons of Table 1") {
    for ((className, make) <- builders; kind <- weaponTypes) {
      val character = make()
      val weapon = newWeapon(kind)
      character.addItem(weapon)
      val allowed = equipTable(className).contains(kind)
      val clue = s"$className with $kind"

      assertEquals(character.canEquip(kind.weaponClass), allowed, clue)
      if (allowed) {
        weapon.equipTo(character)
        assertEquals(character.getWeapon, Some(weapon), clue)
      } else {
        intercept[InvalidWeaponException] {
          weapon.equipTo(character)
        }
        assertEquals(character.getWeapon, None, clue)
      }
    }
  }

  // Equipping

  test("A character starts without a weapon") {
    assertEquals(knight.getWeapon, None)
  }

  test("Equipping a weapon makes the character its owner") {
    val sword = new Sword("Sword", 30, 2.0)
    equipFromInventory(knight, sword)
    assertEquals(knight.getWeapon, Some(sword))
    assertEquals(sword.getOwner, Some(knight))
  }

  test("A weapon without an owner has none") {
    assertEquals(new Sword("Sword", 30, 2.0).getOwner, None)
  }

  test("Equipping the same weapon again changes nothing") {
    val sword = new Sword("Sword", 30, 2.0)
    equipFromInventory(knight, sword)
    sword.equipTo(knight)
    assertEquals(knight.getWeapon, Some(sword))
    assertEquals(sword.getOwner, Some(knight))
  }

  test("A failed equip keeps the previous weapon and its owner") {
    val sword = new Sword("Sword", 30, 2.0)
    val wand = new Wand("Wand", 5, 1.0, 15)
    equipFromInventory(knight, sword)
    knight.addItem(wand) // in the inventory, but forbidden for a knight
    intercept[InvalidWeaponException] {
      wand.equipTo(knight)
    }
    assertEquals(knight.getWeapon, Some(sword))
    assertEquals(sword.getOwner, Some(knight))
    assertEquals(wand.getOwner, None)
  }

  test("A defeated character cannot equip a weapon") {
    val sword = new Sword("Sword", 30, 2.0)
    knight.addItem(sword)
    knight.setHp(-100)
    intercept[NoHealthException] {
      sword.equipTo(knight)
    }
    assertEquals(knight.getWeapon, None)
    assertEquals(sword.getOwner, None)
  }

  test("A character attacks with the damage of its current weapon") {
    val target = enemyAt(map.getTile(3, 3).get) // defense 5.0
    equipFromInventory(knight, new Sword("Sword", 30, 2.0))
    knight.execute(new Attack("Attack"), target)
    assertEquals(target.getHp, 75) // 30 - 5
    equipFromInventory(knight, new Dagger("Dagger", 10, 1.0))
    knight.execute(new Attack("Attack"), target)
    assertEquals(target.getHp, 70) // 10 - 5
  }

  test("A character cannot equip a weapon that is not in its inventory") {
    val sword = new Sword("Sword", 30, 2.0)
    intercept[ItemNotInInventoryException] {
      sword.equipTo(knight)
    }
    assertEquals(knight.getWeapon, None)
    assertEquals(sword.getOwner, None)
  }

  test("A weapon in another character's inventory cannot be equipped") {
    val sword = new Sword("Sword", 30, 2.0)
    archer.addItem(sword)
    intercept[ItemNotInInventoryException] {
      sword.equipTo(knight)
    }
    assertEquals(knight.getWeapon, None)
    assertEquals(sword.getOwner, None)
  }

  test("Equipping a weapon keeps it in the inventory") {
    val sword = new Sword("Sword", 30, 2.0)
    equipFromInventory(knight, sword)
    assert(knight.hasItem(sword))
  }

  test("The EquipWeapon action with a weapon outside the inventory throws and equips nothing") {
    val sword = new Sword("Sword", 30, 2.0)
    intercept[ItemNotInInventoryException] {
      knight.execute(new EquipWeapon("Equip", sword), knight)
    }
    assertEquals(knight.getWeapon, None)
  }

  test("A character cannot be made to equip a weapon from another character's inventory") {
    val sword = new Sword("Sword", 30, 2.0)
    knight.addItem(sword)
    intercept[ItemNotInInventoryException] {
      knight.execute(new EquipWeapon("Equip", sword), thief) // thief doesn't hold it
    }
    assertEquals(thief.getWeapon, None)
  }

  // Equipping through the action system

  test("The EquipWeapon action equips the weapon on the character") {
    val sword = new Sword("Sword", 30, 2.0)
    knight.addItem(sword)
    knight.execute(new EquipWeapon("Equip", sword), knight)
    assertEquals(knight.getWeapon, Some(sword))
    assertEquals(sword.getOwner, Some(knight))
  }

  test("The EquipWeapon action with a forbidden weapon throws an exception and keeps the old weapon") {
    val sword = new Sword("Sword", 30, 2.0)
    val staff = new Staff("Staff", 6, 1.0, 20)
    equipFromInventory(knight, sword)
    knight.addItem(staff)
    intercept[InvalidWeaponException] {
      knight.execute(new EquipWeapon("Equip", staff), knight)
    }
    assertEquals(knight.getWeapon, Some(sword))
  }

  test("An enemy cannot execute the EquipWeapon action") {
    val enemy = enemyAt(tile)
    intercept[InvalidActionException] {
      enemy.execute(new EquipWeapon("Equip", new Sword("Sword", 30, 2.0)), enemy)
    }
  }

  test("An enemy cannot be the target of the EquipWeapon action") {
    val enemy = enemyAt(tile)
    val sword = new Sword("Sword", 30, 2.0)
    intercept[InvalidTargetException] {
      knight.execute(new EquipWeapon("Equip", sword), enemy)
    }
    assertEquals(knight.getWeapon, None)
  }

  // Action bar maximum

  test("Without a weapon the action bar maximum is the weight of the character") {
    assertEquals(knight.getActionBarMax, 5.0)
    assertEquals(thief.getActionBarMax, 2.0)
  }

  test("The action bar maximum adds half the weight of the equipped weapon") {
    equipFromInventory(knight, new Sword("Sword", 30, 2.0))
    assertEquals(knight.getActionBarMax, 6.0) // 5.0 + 0.5 * 2.0
    equipFromInventory(whiteMage, new Staff("Staff", 6, 4.0, 20))
    assertEquals(whiteMage.getActionBarMax, 4.0) // 2.0 + 0.5 * 4.0
  }

  test("The action bar maximum follows a change of weapon") {
    equipFromInventory(knight, new Sword("Sword", 30, 2.0))
    equipFromInventory(knight, new Dagger("Dagger", 10, 5.0))
    assertEquals(knight.getActionBarMax, 7.5) // 5.0 + 0.5 * 5.0
  }

  // Inventory

  test("A character starts with an empty inventory") {
    val potion: Item = new Healing("Potion")
    assert(!knight.hasItem(potion))
  }

  test("An item can be added to and removed from the inventory") {
    val potion: Item = new Healing("Potion")
    knight.addItem(potion)
    assert(knight.hasItem(potion))
    knight.removeItem(potion)
    assert(!knight.hasItem(potion))
  }

  test("Weapons can also be stored in the inventory") {
    val sword: Item = new Sword("Sword", 30, 2.0)
    thief.addItem(sword)
    assert(thief.hasItem(sword))
  }

  test("Adding the same item twice and removing it once empties the inventory") {
    val potion: Item = new Healing("Potion")
    knight.addItem(potion)
    knight.addItem(potion)
    knight.removeItem(potion)
    assert(!knight.hasItem(potion))
  }

  test("Removing an item that is not in the inventory changes nothing") {
    val potion: Item = new Healing("Potion")
    val other: Item = new Healing("Other")
    knight.addItem(potion)
    knight.removeItem(other)
    assert(knight.hasItem(potion))
  }

  test("Each character has its own inventory") {
    val potion: Item = new Healing("Potion")
    knight.addItem(potion)
    assert(!archer.hasItem(potion))
  }

  // Possible actions

  test("Only black mages can cast Thunder and Meteor") {
    assert(blackMage.getPossibleActions.contains(classOf[Thunder]))
    assert(blackMage.getPossibleActions.contains(classOf[Meteor]))
    assert(!blackMage.getPossibleActions.contains(classOf[Heal]))
    assert(!blackMage.getPossibleActions.contains(classOf[Purify]))
  }

  test("Only white mages can cast Heal and Purify") {
    assert(whiteMage.getPossibleActions.contains(classOf[Heal]))
    assert(whiteMage.getPossibleActions.contains(classOf[Purify]))
    assert(!whiteMage.getPossibleActions.contains(classOf[Thunder]))
    assert(!whiteMage.getPossibleActions.contains(classOf[Meteor]))
  }

  test("Non-magical characters cannot cast any spell") {
    for (character <- Seq[Character](knight, archer, thief)) {
      val actions = character.getPossibleActions
      assert(!actions.contains(classOf[Thunder]))
      assert(!actions.contains(classOf[Meteor]))
      assert(!actions.contains(classOf[Heal]))
      assert(!actions.contains(classOf[Purify]))
    }
  }
}
