package cl.uchile.dcc
package exceptions

import entities.characters.Character

import cl.uchile.dcc.items.Item

case class ItemNotInInventoryException(character: Character, item: Item)
  extends GameplayException(s"${character.name} doesn't have ${item.name} in the inventory")