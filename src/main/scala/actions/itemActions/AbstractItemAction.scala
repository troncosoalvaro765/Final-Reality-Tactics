package cl.uchile.dcc
package actions.itemActions

import items.Item

/** Base class of the item actions.
 *
 * @param name the name of the action.
 * @param item the item used by the action.
 */
abstract class AbstractItemAction(val name: String, val item: Item) extends ItemAction
