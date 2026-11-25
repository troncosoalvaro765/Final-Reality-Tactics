package cl.uchile.dcc
package gameplay

class ExceptionTest extends FunSuite with BeforeAndAfterEach {
  var tileA: Tile = _
  var tileB: Tile = _
  var knight: Character = _
  var mage: MagicalCharacter = _
  var enemy: Enemy = _

  override def beforeEach(): Unit = {
    tileA = new Tile()
    tileB = new Tile()
    knight = new Knight("Hector", 100)
    mage = new Mage("Gandalf", 100, 50)
    enemy = new Enemy("Goblin", 50)
    knight.currentTile = tileA
  }

  test("Moving to a tile that is not adjacent throws InvalidMoveException") {
    // tileB is not in tileA.adjacentTiles
    assertThrows[InvalidMoveException] {
      knight.moveTo(tileB)
    }
  }

  test("An entity with no health points cannot act") {
    tileA.adjacentTiles += tileB
    knight.hp = 0
    assertThrows[NoHealthException] {
      knight.moveTo(tileB)
    }
  }

  test("A defeated entity cannot receive actions") {
    knight.equip(new Sword())
    enemy.hp = 0
    assertThrows[DefeatedEntityException] {
      knight.attack(enemy)
    }
  }

  test("Healing can only target characters and Purify only enemies") {
    mage.equip(new Staff())
    assertThrows[InvalidSpellTargetException] {
      mage.cast(new Healing, enemy)
    }
    assertThrows[InvalidSpellTargetException] {
      mage.cast(new Purify, knight)
    }
  }

  test("Every exception is a GameException and explains the reason of the failure") {
    val e = intercept[GameException] {
      knight.attack(enemy) // knight has no weapon equipped
    }
    assert(e.isInstanceOf[NoWeaponException])
    assert(e.getMessage.nonEmpty)
  }
}
