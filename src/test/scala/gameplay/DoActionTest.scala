package cl.uchile.dcc
package gameplay

import controller.TurnScheduler
import entities.Enemy
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.entities.characters.magical.{BlackMage, WhiteMage}
import cl.uchile.dcc.entities.characters.nonMagical.{Archer, Knight}
import cl.uchile.dcc.items.potions.Healing
import cl.uchile.dcc.map.Tile
import munit.FunSuite

import scala.collection.mutable.ArrayBuffer

class DoActionTest extends FunSuite {

  var char1: Character = _
  var char2: Character = _
  var enemy1: Enemy = _
  
  var healingPotion: Healing = _
  
  var tile1: Tile = _
  var tile2: Tile = _

  override def beforeEach(context: BeforeEach): Unit = {
    char1 = new Character("Knight", new Knight)
    char2 = new Character("White Mage", new WhiteMage)
    enemy1 = new Enemy("Black Mage", new BlackMage)

    healingPotion =  new Healing("Healing potion")

    tile1 = new Tile(1, 1)
    tile2 = new Tile(2, 2)
  }

  test("Using the action EquipWeapons updates an entity´s weapon"){
    // Updating char2 weapon
  }
  
  test("An attack makes the receiver lose hp"){
    // enemy1 attacks char1
  }
  
  test("Using a potion restores an entity´s hp"){
    // char1 uses the healing potion
  }
  
  test("Using the action Move changes an entity's position"){
    
  }
  
  test("A magical character can use a Spell Action"){
    // char2 uses Thunder
  }
}