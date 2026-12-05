package cl.uchile.dcc
package initializations

import actions.itemActions.UsePotion
import entities.Enemy
import entities.characters.{Character, MagicalCharacter}
import entities.characters.magical.{BlackMage, WhiteMage}
import entities.characters.nonMagical.{Archer, Knight, Thief}
import factories.characters.{ArcherClass, BlackMageClass, CharacterClass, CharacterFactory,
  CharacterFactoryTrait, KnightClass, ThiefClass, WhiteMageClass}
import factories.enemies.{EnemyFactory, EnemyFactoryTrait}
import factories.potions.{HealingType, MagicalStrengthType, ManaType, PotionFactory,
  PotionFactoryTrait, PotionType, StrengthType}
import factories.weapons.{BowType, DaggerType, StaffType, SwordType, WandType, WeaponFactory,
  WeaponFactoryTrait, WeaponType}
import items.potions.{Healing, MagicalStrength, Mana, Strength}
import items.weapons.basic.{Bow, Dagger, Sword}
import items.weapons.magical.{Staff, Wand}
import map.Tile
import cl.uchile.dcc.TestSetup

import munit.FunSuite

import scala.util.Try

class FactoryTest extends FunSuite with TestSetup {

  var tile: Tile = _

  override def beforeEach(context: BeforeEach): Unit = {
    tile = newMap(3, 3).getTile(2, 2).get
  }

  private val characterClasses: Seq[CharacterClass] =
    Seq(KnightClass, ArcherClass, ThiefClass, BlackMageClass, WhiteMageClass)
  private val weaponTypes: Seq[WeaponType] =
    Seq(SwordType, DaggerType, BowType, WandType, StaffType)
  private val potionTypes: Seq[PotionType] =
    Seq(HealingType, StrengthType, ManaType, MagicalStrengthType)

  // ---------- Character factory ----------

  test("The character factory creates a character of the requested class") {
    val factory: CharacterFactoryTrait = new CharacterFactory
    assert(factory.create(KnightClass, "C", tile, 90).isInstanceOf[Knight])
    assert(factory.create(ArcherClass, "C", tile, 90).isInstanceOf[Archer])
    assert(factory.create(ThiefClass, "C", tile, 90).isInstanceOf[Thief])
    assert(factory.create(BlackMageClass, "C", tile, 90, 50).isInstanceOf[BlackMage])
    assert(factory.create(WhiteMageClass, "C", tile, 90, 50).isInstanceOf[WhiteMage])
  }

  test("A created character has the given name and health, a tile, and no weapon") {
    val factory = new CharacterFactory
    for (kind <- characterClasses) {
      val character = factory.create(kind, "Hero", tile, 90, 40)
      assertEquals(character.getName, "Hero", kind.toString)
      assertEquals(character.getHp, 90, kind.toString)
      assertEquals(character.getMaxHp, 90, kind.toString)
      assertEquals(character.getCurrentTile, tile, kind.toString)
      assert(tile.getEntities.contains(character), kind.toString)
      assertEquals(character.getWeapon, None, kind.toString)
    }
  }

  test("Mages get the requested maximum mana and start with half of it") {
    val factory = new CharacterFactory
    val black = factory.create(BlackMageClass, "Black", tile, 90, 70).asInstanceOf[MagicalCharacter]
    val white = factory.create(WhiteMageClass, "White", tile, 90, 60).asInstanceOf[MagicalCharacter]
    assertEquals(black.getMaxMana, 70.0)
    assertEquals(black.getMana, 35.0)
    assertEquals(white.getMaxMana, 60.0)
    assertEquals(white.getMana, 30.0)
  }

  test("A mage created without a maximum mana has none") {
    val mage = new CharacterFactory().create(WhiteMageClass, "White", tile, 90)
      .asInstanceOf[MagicalCharacter]
    assertEquals(mage.getMaxMana, 0.0)
    assertEquals(mage.getMana, 0.0)
  }

  test("Non-magical characters ignore the maximum mana") {
    val knight = new CharacterFactory().create(KnightClass, "Knight", tile, 90, 70)
    assert(!knight.isInstanceOf[MagicalCharacter])
  }

  test("Every call creates a new character") {
    val factory = new CharacterFactory
    val first = factory.create(KnightClass, "Knight", tile, 90)
    val second = factory.create(KnightClass, "Knight", tile, 90)
    assert(first ne second)
  }

  test("Each character class knows if it is magical") {
    assert(!KnightClass.isMagical)
    assert(!ArcherClass.isMagical)
    assert(!ThiefClass.isMagical)
    assert(BlackMageClass.isMagical)
    assert(WhiteMageClass.isMagical)
  }

  test("The magical flag of a class matches the characters it creates") {
    val factory = new CharacterFactory
    for (kind <- characterClasses)
      assertEquals(factory.create(kind, "C", tile, 90, 50).isInstanceOf[MagicalCharacter],
        kind.isMagical, kind.toString)
  }

  test("Character classes print their own name, which the controller uses for naming") {
    assertEquals(KnightClass.toString, "KnightClass")
    assertEquals(WhiteMageClass.toString, "WhiteMageClass")
  }

  // ---------- Weapon factory ----------

  test("The weapon factory creates the requested type of weapon") {
    val factory: WeaponFactoryTrait = new WeaponFactory
    assert(factory.create(SwordType, "W", 12, 3.5).isInstanceOf[Sword])
    assert(factory.create(DaggerType, "W", 12, 3.5).isInstanceOf[Dagger])
    assert(factory.create(BowType, "W", 12, 3.5).isInstanceOf[Bow])
    assert(factory.create(WandType, "W", 12, 3.5, 25).isInstanceOf[Wand])
    assert(factory.create(StaffType, "W", 12, 3.5, 25).isInstanceOf[Staff])
  }

  test("A created weapon has the given name, attack points and weight, and no owner") {
    val factory = new WeaponFactory
    for (kind <- weaponTypes) {
      val weapon = factory.create(kind, "Blade", 12, 3.5, 25)
      assertEquals(weapon.getName, "Blade", kind.toString)
      assertEquals(weapon.getDamage, 12, kind.toString)
      assertEquals(weapon.getWeight, 3.5, kind.toString)
      assertEquals(weapon.getOwner, None, kind.toString)
    }
  }

  test("Only wands and staffs get magic attack points") {
    val factory = new WeaponFactory
    for (kind <- weaponTypes) {
      val magical = kind == WandType || kind == StaffType
      val weapon = factory.create(kind, "Blade", 12, 3.5, 25)
      assertEquals(weapon.isMagical, magical, kind.toString)
      assertEquals(weapon.getMagicDamage, if (magical) 25 else 0, kind.toString)
    }
  }

  test("A magical weapon created without magic attack points has none") {
    assertEquals(new WeaponFactory().create(WandType, "Wand", 5, 1.0).getMagicDamage, 0)
  }

  test("The class of each weapon type matches the weapons that the factory creates") {
    val factory = new WeaponFactory
    for (kind <- weaponTypes)
      assert(factory.create(kind, "W", 12, 3.5, 25).getClass == kind.weaponClass, kind.toString)
  }

  test("Weapon types are all different") {
    assertEquals(weaponTypes.map(_.weaponClass).toSet.size, 5)
  }

  // ---------- Potion factory ----------

  test("The potion factory creates the requested type of potion") {
    val factory: PotionFactoryTrait = new PotionFactory
    assert(factory.create(HealingType, "P").isInstanceOf[Healing])
    assert(factory.create(StrengthType, "P").isInstanceOf[Strength])
    assert(factory.create(ManaType, "P").isInstanceOf[Mana])
    assert(factory.create(MagicalStrengthType, "P").isInstanceOf[MagicalStrength])
  }

  test("A created potion has the given name") {
    val factory = new PotionFactory
    for (kind <- potionTypes)
      assertEquals(factory.create(kind, "Elixir").getName, "Elixir", kind.toString)
  }

  test("Only mana and magical strength potions are magical") {
    assert(!HealingType.isMagical)
    assert(!StrengthType.isMagical)
    assert(ManaType.isMagical)
    assert(MagicalStrengthType.isMagical)
  }

  test("The magical flag of a potion type matches who can drink it") {
    val factory = new PotionFactory
    for (kind <- potionTypes) {
      val knight = knightAt(tile)
      val potion = factory.create(kind, "P")
      knight.addItem(potion)
      val rejected = Try(knight.execute(new UsePotion("Use", potion), knight)).isFailure
      assertEquals(rejected, kind.isMagical, kind.toString)
    }
  }

  // ---------- Enemy factory ----------

  test("The enemy factory creates an enemy with the given stats") {
    val factory: EnemyFactoryTrait = new EnemyFactory
    val enemy = factory.create("Goblin", tile, 120, 25, 7, 15.0)
    assertEquals(enemy.getName, "Goblin")
    assertEquals(enemy.getHp, 120)
    assertEquals(enemy.damage, 25)
    assertEquals(enemy.getDefense, 7.0)
    assertEquals(enemy.getWeight, 15.0)
    assertEquals(enemy.getActionBarMax, 15.0)
  }

  test("A created enemy stands on its tile") {
    val enemy = new EnemyFactory().create("Goblin", tile, 120, 25, 7, 15.0)
    assertEquals(enemy.getCurrentTile, tile)
    assert(tile.getEntities.contains(enemy))
  }

  test("Every call to the enemy factory creates a new enemy") {
    val factory = new EnemyFactory
    val first: Enemy = factory.create("Goblin", tile, 120, 25, 7, 15.0)
    val second: Enemy = factory.create("Goblin", tile, 120, 25, 7, 15.0)
    assert(first ne second)
  }
}