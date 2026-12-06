package cl.uchile.dcc
package gameplay

import actions.Action
import actions.itemActions.UsePotion
import actions.spells.{Heal, Thunder}
import actions.standardActions.{Attack, Move}
import entities.Enemy
import entities.characters.magical.{BlackMage, WhiteMage}
import entities.characters.nonMagical.Knight
import exceptions.*
import items.potions.{Healing, Mana}
import items.weapons.Weapon
import items.weapons.basic.Sword
import items.weapons.magical.{Staff, Wand}
import map.{GameMap, Tile}
import cl.uchile.dcc.TestSetup

import munit.FunSuite

class ExceptionTest extends FunSuite with TestSetup {

  var map: GameMap = _
  var tileA: Tile = _ // (1, 1)
  var tileB: Tile = _ // (3, 3)
  var knight: Knight = _
  var mage: BlackMage = _
  var enemy: Enemy = _
  var sword: Weapon = _
  var potion: Healing = _

  override def beforeEach(context: BeforeEach): Unit = {
    map = newMap(3, 3)
    tileA = map.getTile(1, 1).get
    tileB = map.getTile(3, 3).get
    knight = knightAt(tileA, "Arthur")
    mage = blackMageAt(tileA, "Merlin")
    enemy = enemyAt(tileB, "Goblin")
    sword = new Sword("Excalibur", 30, 2.0)
    potion = new Healing("Elixir")
  }

  // Messages 

  test("InvalidMoveException explains that the tile is not adjacent") {
    val e = InvalidMoveException(tileA, tileB)
    assertEquals(e.getMessage, "Invalid move: the target tile is not adjacent")
  }

  test("NoHealthException names the entity that is knocked out") {
    val e = NoHealthException(knight)
    assert(e.getMessage.contains("Arthur"))
    assert(e.getMessage.contains("knocked out"))
  }

  test("DefeatedEntityException names the entity that is knocked out") {
    val e = DefeatedEntityException(enemy)
    assert(e.getMessage.contains("Goblin"))
    assert(e.getMessage.contains("knocked out"))
  }

  test("InsufficientManaException states the mana that was required") {
    val e = InsufficientManaException(20.0, 5.0)
    assertEquals(e.getMessage, "Insufficient mana: 20.0 required")
  }

  test("NoWeaponException names the character without a weapon") {
    assertEquals(NoWeaponException(knight).getMessage, "Arthur doesn't have a weapon!")
  }

  test("NoMagicalWeaponException names the mage that needs a magical weapon") {
    assertEquals(NoMagicalWeaponException(mage).getMessage,
      "Merlin needs a MagicalWeapon in order to cast spells")
  }

  test("InvalidWeaponException names the character and the weapon") {
    assertEquals(InvalidWeaponException(knight, sword).getMessage,
      "Arthur can't equip Excalibur")
  }

  test("InvalidActionException names the source that cannot do the action") {
    val e = InvalidActionException(enemy)
    assert(e.getMessage.contains("Goblin"))
    assert(e.getMessage.contains("execute this action"))
  }

  test("ItemNotInInventoryException names the character and the item") {
    assertEquals(ItemNotInInventoryException(knight, potion).getMessage,
      "Arthur doesn't have Elixir in the inventory")
  }

  test("InvalidPotionException names the character and the potion") {
    assertEquals(InvalidPotionException(knight, potion).getMessage, "Arthur can't use Elixir")
  }

  test("InvalidTargetException names the rejected action") {
    assertEquals(InvalidTargetException(new Attack("Strike")).getMessage,
      "This target can't receive Strike")
  }

  // Data

  test("An exception keeps the data it was created with") {
    assertEquals(InvalidMoveException(tileA, tileB).from, tileA)
    assertEquals(InvalidMoveException(tileA, tileB).to, tileB)
    assertEquals(NoHealthException(knight).entity, knight: entities.Entity)
    assertEquals(InsufficientManaException(20.0, 5.0).required, 20.0)
    assertEquals(InsufficientManaException(20.0, 5.0).available, 5.0)
    assertEquals(InvalidWeaponException(knight, sword).weapon, sword)
    assertEquals(ItemNotInInventoryException(knight, potion).item, potion: items.Item)
    assertEquals(InvalidPotionException(knight, potion).potion, potion: items.potions.Potion)
  }

  test("Exceptions created with the same data are equal") {
    assertEquals(NoWeaponException(knight), NoWeaponException(knight))
    assertNotEquals(NoWeaponException(knight), NoWeaponException(knightAt(tileA, "Other")))
  }

  // Hierarchy

  private def allExceptions: Seq[GameplayException] = Seq(
    InvalidMoveException(tileA, tileB),
    NoHealthException(knight),
    InsufficientManaException(20.0, 5.0),
    DefeatedEntityException(enemy),
    NoWeaponException(knight),
    NoMagicalWeaponException(mage),
    InvalidWeaponException(knight, sword),
    InvalidActionException(enemy),
    ItemNotInInventoryException(knight, potion),
    InvalidPotionException(knight, potion),
    InvalidTargetException(new Attack("Attack"))
  )

  test("Every game exception is a GameplayExceptions with a message") {
    for (e <- allExceptions) {
      assert(e.isInstanceOf[Exception], e.getClass.getSimpleName)
      assert(e.getMessage.nonEmpty, e.getClass.getSimpleName)
    }
  }

  test("Every game exception is a different class") {
    assertEquals(allExceptions.map(_.getClass).toSet.size, allExceptions.size)
  }

  test("A GameplayExceptions can be caught without knowing the specific kind") {
    val caught = intercept[GameplayException] {
      throw NoWeaponException(knight)
    }
    assert(caught.isInstanceOf[NoWeaponException])
  }

  // The game throws them 

  test("Each failure of the game raises its own exception") {
    val staff = new Staff("Staff", 6, 2.0, 20)
    val cases: Seq[(() => Unit, Class[_ <: GameplayException])] = Seq(
      (() => knightAt(tileA, "K1").moveTo(tileB),
        classOf[InvalidMoveException]),
      (() => { val k = knightAt(tileA, "K2"); k.setHp(-100); k.moveTo(map.getTile(2, 1).get) },
        classOf[NoHealthException]),
      (() => { val k = knightAt(tileA, "K3"); k.setHp(-100); enemy.execute(new Attack("A"), k) },
        classOf[DefeatedEntityException]),
      (() => knightAt(tileA, "K4").execute(new Attack("A"), enemy),
        classOf[NoWeaponException]),
      (() => { val m = blackMageAt(tileA, "M1"); m.execute(new Thunder("T", m), enemy) },
        classOf[NoMagicalWeaponException]),
      (() => { val m = blackMageAt(tileA, "M2"); equipFromInventory(m, staff); m.setMana(-50)
        m.execute(new Thunder("T", m), enemy) },
        classOf[InsufficientManaException]),
      (() => { val k = knightAt(tileA, "K5"); val w = new Wand("W", 5, 1.0, 15); k.addItem(w)
        w.equipTo(k) },
        classOf[InvalidWeaponException]),
      (() => enemy.execute(new UsePotion("U", new Healing("H")), enemy),
        classOf[InvalidActionException]),
      (() => { val k = knightAt(tileA, "K6"); k.execute(new UsePotion("U", new Healing("H")), k) },
        classOf[ItemNotInInventoryException]),
      (() => { val k = knightAt(tileA, "K7"); val p = new Mana("M"); k.addItem(p)
        k.execute(new UsePotion("U", p), k) },
        classOf[InvalidPotionException]),
      (() => { val w = whiteMageAt(tileA, "W1"); equipFromInventory(w, staff)
        w.execute(new Heal("H", w), enemy) },
        classOf[InvalidTargetException])
    )
    for (((thunk, expected), i) <- cases.zipWithIndex) {
      val e = intercept[GameplayException](thunk())
      assertEquals(e.getClass, expected, s"case $i")
      assert(e.getMessage.nonEmpty, s"case $i")
    }
  }
}