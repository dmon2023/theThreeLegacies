# The Three Legacies · 1.17.1

🌐 [Deutsch](README.de.md) · **English**

Developed by dmon & Nyx (OpenAI Codex, GPT-6). 🖤

**New here?** The [player guide](PLAYERGUIDE.md) takes you from your first dream to the throne. The [story](STORY.md) tells of Tur Tur’s role at the bridge. The [roadmap](ROADMAP.md) tracks campaign development. The [changelog](CHANGELOG.md) covers releases from 1.16.3 onward.

## Installation

Minecraft Java 26.4.1 · Java 25 · Fabric Loader 0.20.1 · Fabric API 0.170.0+26.4.1

## Campaign and progression

After your first sleep, choose **Soul**, **Blood**, **Bone** or **Freedom**. Reopen the selection with `/legacy`. Confirm a weapon path to receive a stone tablet. If your inventory was full or you lost the tablet, talk to Tur Tur without a shard. Right-click the tablet or type `/legacy` to view your mission, prophecy and race standings.

| Counter | Stored on | Purpose |
| --- | --- | --- |
| Hunt and weapon trial | Each player and path in this world | Unlock the ritual and a one-time personal weapon reward |
| Weapon kills and ascensions | The individual weapon | Determine bonus damage and abilities |
| Essences | The chestplate | Unlock set bonuses and count toward victory |

**Winning the race** requires an active path, all four matching armor pieces equipped, at least 1,000 essences in the chestplate and the matching weapon in your inventory, all at once. Gear from any source counts. Personal mission completion and ascension are optional. The server checks every ten ticks. The first completion summons the assembly. The record of the race winner survives later changes of ruler.

**Gathering essences.** Wear the full set. Each kill credited to you grants one essence, or two with the matching weapon in your main hand. The armor counts kills independently of the weapon trial’s target list. Essences change hands with the chestplate.

**Multiplayer and death.** Multiple players can choose the same path. The tablet shows how many guardians have fallen on each path and whether anyone has completed it. Individual choices stay private. You can carry and trade other paths’ equipment but can only use it on its own path. You keep your choice and mission progress on death. World inventory rules govern your gear.

### Weapon trials

The three base weapons have no crafting recipes. The tablet counts victories on your active path. In the Overworld, hold the tablet in your main hand and right-click the following blocks.

| Path | Hunt | Site and ritual | Personal opponent | Weapon |
| --- | --- | --- | --- | --- |
| Soul | 50 undead | Whispering Crypt · Four soul soil blocks, then the chiseled deepslate altar | Mordain | Soul Drinker |
| Blood | 30 hostile monsters | Blood Moon Chalice · Cauldron at night under a full moon | Seraphina | Blooddrinker |
| Bone | 64 skeletons | Titan’s Anvil · Four chiseled tuff blocks, then the anvil | Kharum | Bonecrusher |

The four seals lie four blocks from the center in each cardinal direction. Blood skips this step. Seraphina follows the normal lunar cycle. Under normal conditions only the summoner on the matching path can damage their trial opponent. After winning, free an inventory slot and **right-click the center again with the tablet**. You can still collect the reward after the full moon night ends.

### Compass and sanctuaries

**Compass of the Damned** — Place a compass in the center of the crafting table with an echo shard above, below and on each side. In automatic mode in the Overworld, the needle points to your unfinished trial and then the nearest living guardian of your path. Right-click for the name and coordinates. Sneak and right-click to cycle between individual targets and automatic search.

The search starts roughly 500 to 1,250 blocks from world spawn for trials and 1,500 to 4,000 for guardians and the throne. The search radius can grow. Structures appear only in newly generated Overworld chunks. The height of some surface targets becomes known only after generation. On Freedom, talk to Tur Tur to track outstanding sanctuaries. In older worlds where the race is over, the compass can point to the throne once all three weapon paths are complete and you have finished your own objectives.

**Each of the twelve guardians** appears once per world and protects one unique item. Fight them in any order, even before your weapon trial. They warn you first and fight after the first attack. Guardians and throne bosses have 250 health solo and gain 150 effective health per additional fighter. Phase two begins at half health. Regular hits deal at most 50 damage before armor. Each fallen guardian on the same path increases the remaining guardians’ base damage by 10% and shortens the base interval between regular spells by one tick. **Explosions, fire and lightning can destroy the surroundings.**

| Path and set | Chestplate | Crown | Boots | Leggings |
| --- | --- | --- | --- | --- |
| Soul · Damned | Ignara | Nerith | Aelyra | Terrana |
| Blood · Blood Moon | Aurelius | Lumina | Cassian | Seraphiel |
| Bone · Worldbreaker | Thorgrim | Astralis | Chronos | Ymirion |

The [player guide](PLAYERGUIDE.md#the-twelve-guardians) lists all twelve locations and hazards. The player who lands the last hit receives the piece directly. If their inventory is full, the piece glows at their feet and chat shows the coordinates. If no player gets credit, the piece appears where the guardian died.

### Tur Tur and switching paths

Tur Tur appears near players in Overworld deserts between **6 pm and 6 am in game**. Every five seconds he looks for a clear spot under open sky 30 to 60 blocks away. A message and his call announce his arrival. At sunrise he bids farewell in a shower of golden particles.

If Tur Tur is already within 150 horizontal blocks, a second one won’t appear near you. Groups farther apart can meet him simultaneously.

He wears a broad straw hat and blue clothes. His long white braided beard swings as he walks. From 64 blocks away he looks about 16 blocks tall. The closer you get, the smaller he seems. Within four blocks he looks normal. Each player sees him from their own perspective.

All living players within **eight blocks**, except spectators, gain Regeneration II, Saturation II and Resistance II. The aura pulses every 1.25 seconds. Saturation acts instantly. The other two effects last up to 2.5 seconds after you leave.

Tur Tur is invulnerable.

#### Wanderer’s Lantern

Right-click Tur Tur to talk. Each player receives one golden lantern. If your inventory is full, clear a slot and talk to him again. Allow another slot for the tablet.

Right-click the lantern to call Tur Tur once a night in any Overworld biome. The lantern is reusable and has no crafting recipe. He stays for five minutes of gameplay, even past sunrise. If he’s nearby, the lantern gives his coordinates. A failed call leaves that night’s use available.

Test with cheats using `/time set night`, `/summon the_three_legacies:scheinriese` and `/give @s the_three_legacies:wanderer_lantern`.

#### Shard of Forgetting

1. Hold an echo shard in your main hand and a nether star in your offhand. Leave an inventory slot free and right-click an enchanting table.
2. Hold the resulting shard in either hand and talk to Tur Tur. Stay within six blocks until you confirm. Make room for armor you’ll take off.
3. Choose a different path and confirm. Only a successful switch consumes a shard, including switches to and from Freedom. You keep your progress.

### Ages, Freedom and the finale

| Coronation | Effect in the Overworld |
| --- | --- |
| Soul · Age of Destruction | Opens with a thunderstorm. Damned Knights and Soul Hunters can spawn at night. Villagers flee from anyone wearing the full Soul set and iron golems attack them. |
| Blood · Eternal Night | Daytime passes about twice as fast while the world clock runs. Vampires can spawn every night. Every third night is a Blood Moon with a higher spawn chance. |
| Bone · Age of Titans | Bone Giants can spawn even during daylight. A quake shakes players on the ground about every 90 seconds. |

**Freedom.** Talk to Tur Tur without a shard. Select “Listen” within 16 blocks of the center of Ignara’s Volcano, Aurelius’s Cathedral of Light, Thorgrim’s Dwarven Stronghold and Chronos’s Temple of Time. Visit in any order, even after the guardians die. Once you finish all four, active Freedom grants Regeneration I to you and players less than ten blocks away. Balance is optional and allows ages to begin.

**Throne of Eternity.** After 60 seconds the assembly meets in a separate dimension. The 151 × 151 block hall has four starting gates. Combat begins after a ten-second truce. If the claimant falls, a surviving opponent can win by holding the throne alone for 15 seconds. The [player guide](PLAYERGUIDE.md) explains voting and the return trip. Multiplayer combat requires PvP. If a server restart interrupts the finale, a fresh countdown begins when the claimant comes online.

**Older worlds where the race is already over.** Complete each weapon path once in the same world. One person can do all three in succession. Select “To the throne” within six blocks of Tur Tur in the Overworld. Open the tablet again on arrival. The first choice binds the whole world. Both endings are playable solo.

- **Claim throne** summons Gorath. The game records whoever defeats him as ruler. The age continues.
- **Resist** summons Malakar, Valdrian and Gorath in succession. Victory ends extra spawns, earthquakes and accelerated daytime. Villages retain their reaction in the Age of Destruction.

“Travel back” returns you near your saved starting point if a safe spot is available.

## Weapons and combat balance

All three weapons are unbreakable. Weapon kills count in the main hand. Fish in the `AbstractFish` class are excluded. The sword counts indirect kills credited to the player. The spear and mace require the player to be the direct damage source. The mace also excludes Thorns damage.

**Ascension and consecration.** Place a weapon with at least 100 unspent kills in the center of the crafting table and surround it with eight netherite ingots.

Each ascension or consecration turns exactly 100 kills into one rank. All ranks and remaining kills count toward bonus damage. Existing weapons update their bonus when held in the main hand. Excess kills erased by ascension before 1.16.0 cannot be recovered.

| Total kills | Kills per additional damage point | Bonus at end of tier |
| --- | --- | --- |
| 0 to 100 | 5 | +20 |
| 100 to 300 | 20 | +30 |
| 300 to 800 | 50 | +40 |
| 800 to 1,800 | 100 | +50 |
| 1,800 onward | Cap reached | +50 |

In PvP, direct legendary weapon hits and marked soul fireballs deal 60% of their post-armor damage. Before further protective effects, each damage event caps at 11 health points for Soul, 9 for Blood and 14 for Bone. After the cap, a 15% counter bonus applies against the corresponding full enemy set. Soul counters Bone, Bone counters Blood and Blood counters Soul. Regular weapons and attacks against mobs are exempt from this PvP rule.

### Soul Drinker

| Total kills | Ability |
| ---: | --- |
| 5 | Disable a blocking player’s shield for five seconds |
| 10 | Critical melee hits |
| 20 | Smash like a mace after falling more than 1.5 blocks while not gliding. A successful hit resets fall distance. |
| 30 | Strength I, Resistance I and Speed I in the main hand |
| 40 | Fire Resistance and a right-click fireball with a five-second cooldown |
| 50 | Soul Split transfers half the damage to other mobs within six blocks of the target |

**Smash damage.** The first three blocks of a fall add four damage each, the next five add two each and each further block adds one. A five-block fall adds 16 before critical hits, armor and PvP rules. Density increases the bonus using the standard mace formula. The bonus belongs to the same hit.

The following abilities require at least one ascension. At 110, 120, 130, 140, 150 and 160 total kills, unlock Sharpness X, Fire Aspect X, Smite X, Density X, Wind Burst V and Breach X respectively. In the main hand you gain Resistance II at 170, Strength II at 180 and Regeneration II at 190. At 200 the aura deals five magic damage to monsters within ten blocks once per second.

### Blooddrinker

| Blood sacrifices | Ability |
| ---: | --- |
| 5 | Sharpness X |
| 10 | Bloodletting heals up to 2 health points per hit. |
| 20 | Barbs inflict Slowness II for 2 seconds. |
| 30 | Lunge V |
| 40 | Every thrust scores a critical hit and deals 50% more base damage. |
| 50 | Strength II while holding the spear in your main hand |
| 75 | Shield Breaker disables a blocking player’s shield for 5 seconds. |
| 100 | You can consecrate the spear. |

Each of the first four consecrations raises the weapon’s healing cap per hit by one health point, up to six. See below for Blood Moon and PvP limits.

### Bonecrusher

| Kills | Unlock |
| ---: | --- |
| 5 | Density X |
| 10 | Slowness III for three seconds on hit |
| 20 | Smash attacks trigger a shockwave dealing six damage within five blocks |
| 30 | Wind Burst V |
| 40 | Every hit is critical |
| 50 | Right-click to trigger an earthquake dealing twelve base damage within eight blocks. Four-second cooldown. |
| 75 | Breach X |
| 100 | Ascension to Worldbreaker |

Each of the first six ascensions adds two damage to the weapon’s quake, up to 24. The Worldbreaker set has a separate quake ability.

## Armor

All three sets are unbreakable with the base protection of netherite. Wear all four pieces on the matching path for set bonuses. Heart counts are totals excluding absorption. From 500 essences each set can save you from death with half a heart once every five minutes. The chestplate stores the cooldown. Damage that bypasses invulnerability is exempt.

### Blood Moon and Worldbreaker

At 1,000 essences with the matching weapon in your inventory, you become a Vampire Lord or Primal Titan. Without the weapon you keep your hearts and previously unlocked set bonuses.

| Essences | Blood Moon | Worldbreaker |
| --- | --- | --- |
| 0 | Life steal, speed in shade, Blood Mist | Titan jump, fall protection, Earthquake, Slowness I |
| 10 | 11 hearts, Night Vision | 12 hearts |
| 25 | 12 hearts, excess healing charges up to five absorption hearts | 14 hearts, Resistance I |
| 50 | 13 hearts, Blood Mist dodges one attack within two seconds | 17 hearts, heal half a heart every five seconds |
| 100 | 14 hearts, Speed II in shade, mist dash up to six blocks | 20 hearts |
| 250 | 16 hearts, Strength I | 25 hearts, Strength I |
| 500 | 18 hearts, death protection with a swarm of bats and Invisibility | 32 hearts, death protection with five seconds of Resistance V |
| 1,000 | 20 hearts. With weapon, Strength II, Speed III in shade and a ten-block mist dash | 40 hearts. With weapon, double size, longer reach, Strength II and Resistance II |

**Set power.** Sneak and right-click with the tablet or use `/legacy power` to activate your set’s power. Both powers share a twelve-second cooldown.

- **Blood Mist** grants six seconds of Invisibility and Speed IV. Nearby hostile mobs lose track of you. At 50 essences you can dodge one attack in the first two seconds. At 100 the mist dash moves you horizontally in the direction you face if the way is clear and the landing spot safe.
- **Earthquake** launches nearby mobs and deals twelve damage, rising to 25 as a Primal Titan. The set also adds five armor toughness, rising to twelve as a Primal Titan.

**Life steal.** On direct hits the Blood Moon set heals 25% of damage dealt, up to three health points or six as a Vampire Lord. Spear healing stacks with it. Combined healing cannot exceed damage dealt and caps at two health points against players. Direct sunlight halves this amount while wearing the set and suppresses its passive speed. At 25 essences excess healing can fill the absorption shield.

### Armor of the Damned

These individual bonuses work on the Soul path even with an incomplete set.

| Piece | Individual bonus | Item ID |
| --- | --- | --- |
| Crown | Water Breathing and immunity to Blindness | `the_three_legacies:damned_crown` |
| Chestplate | Two extra hearts and Fire Resistance | `the_three_legacies:damned_chestplate` |
| Leggings | Speed II and Jump Boost II | `the_three_legacies:damned_leggings` |
| Boots | Walk on lava and avoid fall damage | `the_three_legacies:damned_boots` |

#### Soul binding

Wear all four pieces to collect one soul for each hostile mob or player you defeat. The chestplate stores the count and displays it in its tooltip. Taking it off preserves progress. Set bonuses require the full set.

| Souls | New set bonus |
| ---: | --- |
| 10 | Regeneration I and the first glowing cracks |
| 25 | Resistance I |
| 50 | 17 hearts |
| 100 | Attackers take 4 damage in return. Charge one absorption heart every ten seconds, up to three. |
| 250 | 20 hearts and immunity to Poison and Wither |
| 500 | 25 hearts. A lethal hit leaves half a heart. The chestplate then recharges for five minutes of gameplay. Damage that bypasses invulnerability is exempt. |
| 1,000 | 30 hearts and black elytra wings. Press jump in midair to glide. Two quick taps give about ten blocks of lift even in flight, with no cooldown. Direction and flight speed affect height. |

The violet cracks intensify at 100, 500 and 1,000 souls. With **Soul Drinker** in your main hand you earn two souls per enemy. With **Dmonski** in your inventory the set also grants Luck II.

#### Becoming a Soul Lord

At 1,000 souls or more the full set with Soul Drinker in your inventory triggers an eight-second transformation. Players within 32 blocks see the darkness and title. Lightning is purely visual. The final shockwave pushes away non-allied mobs.

The game records the completed transformation per player and save. Runes and the wing aura return whenever you wear the full set with at least 1,000 souls and carry the sword again. You can glide without the sword.

## Testing and development

Use a separate test world. Choose Soul after sleeping, equip all four pieces and keep the sword in your inventory to trigger the first victory.

```mcfunction
/give @s the_three_legacies:damned_crown
/give @s the_three_legacies:damned_chestplate[the_three_legacies:kills=1000]
/give @s the_three_legacies:damned_leggings
/give @s the_three_legacies:damned_boots
/give @s the_three_legacies:souldrinker
```

Other examples include `/give @s the_three_legacies:damned_compass`, `/give @s the_three_legacies:prophecy` and `/give @s the_three_legacies:bonecrusher[the_three_legacies:kills=100]`.

**Restoring unique items.** After a guardian dies, a game master in Creative mode can run a command such as `/legacy restore_ignara` with an empty inventory slot. The new piece has zero essences and invalidates every earlier copy of that piece in the world.

**Other content.** The chat message `dmonski dmonski dmonski` grants Dmonski once per hour of world time. The cooldown applies per player and persists through death and server restarts. Dmonski grants Haste I and Night Vision while in your inventory. Lemon content is on hold.

### Build and tests

Run these commands from the project directory with JDK 25 and a local Gradle installation. The project currently has no Gradle Wrapper launcher.

| Command | Purpose |
| --- | --- |
| `gradle build` | Build the release JAR in `build/libs/` |
| `gradle runClient` | Start the development client |
| `gradle runGameTest` | Run server tests for Tur Tur, guardians, loot, weapon trials, victory, both endings, damage caps and set bonuses |

Also check visuals in the client and test duels with real players.

### Release

> **Bump the mod version before every release!**
> Increase `mod_version` in [gradle.properties](gradle.properties) before building the JAR.
> For bug fixes, increment the last number (e.g. `1.4.0 → 1.4.1`).
> For features such as the apparent giant, increment the middle number and reset the last to zero (e.g. `1.3.0 → 1.4.0`).
> Check the version in the JAR filename under `build/libs/`. Gradle copies it into `fabric.mod.json` automatically.
> After successful tests, copy only the release JAR from `build/libs/` to `\\192.168.178.1\fritz.nas\Dokumente\`. Compare the SHA-256 checksums.
