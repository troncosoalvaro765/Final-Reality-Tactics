package cl.uchile.dcc

import controller.observer.{BaseSubject, Observer, Subject}
import factories.potions.{PotionFactory, PotionType}
import factories.weapons.{WeaponFactory, WeaponType}
import items.potions.Potion
import items.weapons.Weapon

import cl.uchile.dcc.actions.Action
import cl.uchile.dcc.actions.actionSystem.{Source, Target}
import cl.uchile.dcc.actions.itemActions.{EquipWeapon, UsePotion}
import cl.uchile.dcc.actions.spells.{Heal, Meteor, Purify, Spell, Thunder}
import cl.uchile.dcc.actions.standardActions.{Attack, Move}

import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer

/** BaseSubject has a protected constructor, so the tests need a concrete subclass. */
class SimpleSubject extends BaseSubject

/** An observer that keeps every notification it receives. */
class RecordingObserver extends Observer {
  val received: ArrayBuffer[(Subject, Any)] = ArrayBuffer()

  override def update(subject: Subject, response: Any): Unit =
    received += ((subject, response))
}

/** A potion factory that remembers which types were requested. */
class RecordingPotionFactory extends PotionFactory {
  val created: ArrayBuffer[PotionType] = ArrayBuffer()

  override def create(kind: PotionType, name: String): Potion = {
    created += kind
    super.create(kind, name)
  }
}

/** A weapon factory that remembers which types were requested. */
class RecordingWeaponFactory extends WeaponFactory {
  val created: ArrayBuffer[WeaponType] = ArrayBuffer()

  override def create(kind: WeaponType, name: String, damage: Int, weight: Double,
                      magicDamage: Int): Weapon = {
    created += kind
    super.create(kind, name, damage, weight, magicDamage)
  }
}

/** A source that can perform the given classes of action but does nothing special with them. */
class PlainSource(val name: String, allowed: Class[_ <: Action]*) extends Source {
  def getPossibleActions: mutable.Set[Class[_ <: Action]] = mutable.Set(allowed*)
}

/** A source that records which perform method each action reached. */
class ProbeSource(name: String, allowed: Class[_ <: Action]*) extends PlainSource(name, allowed*) {
  val calls: ArrayBuffer[String] = ArrayBuffer()

  override def performAttack(a: Attack, t: Target): Unit = calls += "attack"
  override def performMove(m: Move, t: Target): Unit = calls += "move"
  override def performSpell(s: Spell, t: Target): Unit = calls += "spell"
  override def performPotion(p: UsePotion, t: Target): Unit = calls += "potion"
  override def performEquip(e: EquipWeapon, t: Target): Unit = calls += "equip"
}

/** A target that accepts every action and records which receive method it was reached by. */
class ProbeTarget extends Target {
  val received: ArrayBuffer[String] = ArrayBuffer()

  override def receiveAttack(a: Attack, damage: Int): Unit = received += s"attack:$damage"
  override def receiveMove(m: Move): Unit = received += "move"
  override def receivePotion(p: UsePotion): Unit = received += "potion"
  override def receiveEquip(e: EquipWeapon): Unit = received += "equip"
  override def receiveMeteor(m: Meteor): Unit = received += "meteor"
  override def receiveThunder(t: Thunder): Unit = received += "thunder"
  override def receiveHeal(h: Heal): Unit = received += "heal"
  override def receivePurify(p: Purify): Unit = received += "purify"
}