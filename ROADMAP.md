# The Three Legacies · Roadmap

🌐 [Deutsch](ROADMAP.de.md) · **English**

Since 1.15.0 the mod ID has been `the_three_legacies`. Progress carries over within that namespace. There is no migration for earlier test worlds.

All five stages of the [story](STORY.md) have been playable since 1.14.0. Start with the [player guide](PLAYERGUIDE.md). The checks below describe the acceptance criteria. The [README](README.md) lists automated test coverage.

## Campaign rules

| Decision | Rule |
| --- | --- |
| Dream | On your first night, choose Soul, Blood or Bone, or refuse all three offers. |
| Switching paths | Each switch at Tur Tur costs one Shard of Forgetting, including switches to or from Freedom. You keep your progress. |
| Multiplayer | Players on the same path can cooperate or compete. |
| Equipment | You can only use legendary gear from your active path. Loot can change hands. |
| Death | Normal world rules govern equipment drops. Legendary gear has no special protection. |
| Loot | Each guardian awards one armor piece per world, even in a group fight. |
| Victory | One player must have the weapon, full set and at least 1,000 essences of the same path at once. Players cannot pool progress. |
| Solo | One player can complete all three stories in succession in the same world. |
| Freedom | Refusing is a valid choice. Tur Tur can later reveal the secret path of Balance. |

## Stage 1 · The first night

- [x] Temporarily disable lemon trees, lemons, lemonade and both bombs across recipes, loot, the creative menu and world generation. Preserve existing blocks and items when loading old worlds.
- [x] Give the dream three voices and four answers. Save each player’s choice per world and resume the selection after a disconnect.
- [x] Give players a personal tablet with their first mission upon waking. Leave those who refuse free of mandatory quests. Adapt Tur Tur’s dialogue to their choice.
- [x] Save progress, weapon missions and completion separately for each path across death, restarts and switches.
- [x] Provide all text in German and English.
- [x] Let players craft a **Shard of Forgetting** at the altar with an echo shard and a nether star.
- [x] Have Tur Tur show which gear will lose its power. Consume the shard only after the player confirms a different path and the switch succeeds. Cancelling preserves the shard.

**Check** — Two players sleep on the same night and choose independently, even if they pick the same path. Their choices survive a restart. Players who refuse can sleep again without another forced prompt.

## Stage 2 · Three weapon missions

The tablet activates rituals in place of basic crafting recipes. Existing ascensions remain available.

| Path | Mission | Trial and reward |
| --- | --- | --- |
| Soul | Gather 50 souls from undead and light four soul fires in the crypt | Defeat Mordain and draw Soul Drinker from the altar |
| Blood | Gather 30 blood essences and fill the chalice under a full moon | Defeat Seraphina and take Blooddrinker from the chalice |
| Bone | Gather 64 ancient bones and activate four runestones | Defeat Kharum and free Bonecrusher from the anvil |

- [x] Show the objective, progress and next step on the tablet. Let Tur Tur replace lost tablets.
- [x] Tie regular attacks, special abilities, passive bonuses, set effects and essence gains to the active path. Safely unequip incompatible pieces when switching.
- [x] Preserve existing weapons, armor and counters. Quests must never silently remove earned items.

**Check** — Players can carry and hand over a weapon from another path. They can use it once they join its path. A rival can pick up equipment dropped on death.

## Stage 3 · Twelve guardians and three armor sets

- [x] Complete Soul first, connecting the existing Sisters, compass and Soul Lord transformation.
- [x] Add Aurelius, Lumina, Cassian and Seraphiel to Blood. Give Blood Moon armor life steal, Blood Mist and a Vampire Lord transformation.
- [x] Add Thorgrim, Astralis, Chronos and Ymirion to Bone. Give Worldbreaker armor titan jumps, earthquakes and a Primal Titan transformation.
- [x] Include all twelve sanctuaries, guardian dialogues and prophecies in the search. Make the compass follow the active path.
- [x] Protect unique loot against duplication during simultaneous attacks, full inventories and reloads. Award it to the player who lands the final blow by default.

**Check** — Two players on the same path defeat a guardian together. Exactly one piece drops. Combat or trade transfers ownership without creating a copy.

## Stage 4 · The race for the world

- [x] Distinguish weapon progress from the 1,000 essences required to win. Show outstanding requirements.
- [x] Check all victory conditions when a player equips the set. Preserve the history of worlds that have already changed.
- [x] Record the first winner, path and age once per world. Announce the result and allow later completions without overwriting it.
- [x] Give the Age of Destruction, Eternal Night and Age of Titans their own creatures and world events.
- [x] Display progress for all three paths. Keep personal choices secret until revealed.

**Check** — 999 essences fail the check, as do 1,000 without the weapon or with a mismatched armor piece. Two completions in one tick produce one first winner. A solo player can then complete both remaining paths.

## Stage 5 · The fourth answer and the finale

- [x] Have Tur Tur explain the fourth bridge pillar to players who chose Freedom. Give Balance a mission that remains possible after the guardians die.
- [x] Open the way to the Eternal Throne after three distinct paths have been completed. Three players need never be online together.
- [x] Provide two endings, a fight for the throne and a joint stand against Malakar, Valdrian and Gorath. Make both playable solo.

## Rules in the first campaign release

1. Essences stay on the chestplate. Whoever takes it inherits the counter.
2. Each claimant can complete each weapon trial once. Each armor set remains unique worldwide.
3. If a piece is lost for good, a game master in Creative mode can use `/legacy restore_ignara` or the corresponding guardian name to create a replacement with zero essences. This invalidates every earlier copy of that piece.
4. Keeping the weapon in your inventory satisfies the weapon requirement for victory.
5. Balance heals nearby players and allows ages to begin. Joint resistance ends the additional world events.
