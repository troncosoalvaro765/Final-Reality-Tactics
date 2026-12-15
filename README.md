# Final Reality Tactics

A simplified, view-less version of *Final Fantasy Tactics* written in Scala 3 for CC3002.
Two sides (a player with characters and a player with enemies) fight on a grid map, taking turns
according to their action bars. The project implements the **Model** and the **Controller** of
an MVC architecture; there is no graphical view, and everything is verified with `munit` tests.

## Running

```
sbt compile
sbt test
```

## Code organization

All code lives under `cl.uchile.dcc`:

| Package | Contents |
|---|---|
| `entities` | `Entity`, `AEntity`, `Enemy` and the characters (`characters.nonMagical`: Knight, Archer, Thief; `characters.magical`: BlackMage, WhiteMage). |
| `items` | Weapons (`weapons.basic`, `weapons.magical`) and potions. |
| `actions` | The action system: `Action`, `actionSystem` (`Source`, `Target` and the `Targets` capability traits), `standardActions` (Attack, Move), `itemActions` (EquipWeapon, UsePotion) and `spells`. |
| `map` | `GameMap` (the grid) and `Tile`. |
| `factories` | Factories for characters, enemies, weapons and potions, plus the sealed `*Type` / `CharacterClass` enumerations they use. |
| `controller` | `GameController`, `TurnScheduler`, `Player` and the `observer` package. |
| `exceptions` | `GameplayExceptions` and its subclasses. |

## Design decisions

**Model and controller are separated.** Model classes never import the controller. The controller
owns everything that depends on teams or on the flow of the game (who can target whom, whose turn
it is, when the game ends).

**Actions use double dispatch.** `Source.execute(action, target)` checks that the action is in the
source's possible actions and calls `action.execute`, which calls the matching `source.performX`,
which in turn calls `target.receiveX`. Neither the controller nor the tests need to inspect the type
of an action. Every `Source` rejects what it doesn't support by default, and so does every `Target`
(both throw instead of failing silently).

**A failed action does not change the turn.** An action either returns normally (success: the turn
ends) or throws a `GameplayExceptions` subclass. Every action validates everything *before* it
changes any state, so a failure leaves the game untouched and the same unit keeps its turn.

**Single source of truth.** Each fact is stored in one place and the rest is derived:
- The weapon permission table (Table 1) lives only in each class's `allowedWeapons`.
- The action bar maximum is computed on demand, so it stays correct when the weapon changes.
- `TurnScheduler` keeps no copy of the bars; it reads them from the entities.
- Adjacency is built by `GameMap`; a tile's occupants are updated only by the entities themselves.
- Hit points, mana and defense can only be changed through methods that enforce their limits
  (`takeDamage`, `heal`, `restoreMana`, `increaseDefense`).

**Turn cycle.** `GameController.startTurn()` raises all bars until some unit is full and gives the
turn to the one with the largest surplus (ties are broken by registration order).
`executeAction(action, target)` runs the action and, if it succeeds, resets the unit's bar, removes
defeated units and checks for the end of the game.

## Design patterns

- **Visitor / double dispatch**: `Action`, `Source` and `Target`.
- **Factory**: `CharacterFactory`, `EnemyFactory`, `WeaponFactory` and `PotionFactory`, each with a trait so tests can substitute them.
- **Observer**: `Player` is a `Subject` that notifies the `GameController` with a `DefeatedSignal` when all its units are defeated.
- **Template-style abstract classes**: `AEntity`, `AWeapon`, `APotion`, `ASpell` and `AbstractItemAction` hold shared behavior.

## Rules not fixed by the statement

- Mages start with half of their maximum mana.
- Thunder and Meteor ignore the target's defense; only normal attacks subtract it.
- Damage is truncated to an integer once, after the defense is subtracted.
- Magical Strength does not stack, and it is consumed only by a *successful* cast.
- A tile can hold several units. Meteor hits every unit on the target tile.
- Attacks must target the enemy team, and a unit can only equip or consume its own items.
- If a Meteor defeats both sides at once, the game ends in a draw (`getWinner` is `None`).

## Testing

Tests are in `src/test/scala` and use `munit`. They cover the model (equipment, potions, spells,
movement, map), the action system (including invalid targets and actions), the turn scheduler and
the controller (turn order, failed actions, team rules and the end of the game).
