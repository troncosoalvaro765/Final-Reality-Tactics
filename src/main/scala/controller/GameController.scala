package cl.uchile.dcc
package controller

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.controller.observer.{Observer, Subject}
import cl.uchile.dcc.entities.{Enemy, Entity}
import cl.uchile.dcc.entities.characters.Character
import cl.uchile.dcc.exceptions.DefeatedSignal
import factories.*

import cl.uchile.dcc.factories.characters.CharacterFactoryTrait
import cl.uchile.dcc.factories.enemies.EnemyFactory
import cl.uchile.dcc.map.Tile

import scala.collection.mutable.{ArrayBuffer, Set}

// Since many important implementations are in the turnScheduler, the controller must have access to it

class GameController(characterFactory: CharacterFactoryTrait,
                     enemyFactory: EnemyFactory) {


  private val characterPlayer: Player = new Player("Characters")
  private val enemyPlayer: Player = new Player("Enemies")
  
}
