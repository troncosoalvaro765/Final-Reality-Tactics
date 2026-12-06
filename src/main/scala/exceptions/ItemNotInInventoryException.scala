package cl.uchile.dcc
package exceptions

import entities.characters.Character

import cl.uchile.dcc.items.Item

/** A character tried to equip or consume an item that isn't in its inventory.
 *
 * @param character the character that tried to use it.
 * @param item      the missing item.
 */
case class ItemNotInInventoryException(character: Character, item: Item)
  extends GameplayException(s"${character.name} doesn't have ${item.name} in the inventory")