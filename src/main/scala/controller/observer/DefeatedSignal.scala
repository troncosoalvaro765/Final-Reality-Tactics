package cl.uchile.dcc
package controller.observer


import controller.Player

/** Notification sent by a Player to its observers when all its units are defeated. */
case class DefeatedSignal(player: Player)