# Changelog – The Three Legacies

🌐 [Deutsch](CHANGELOG.de.md) · **English**

All versions listed here were released for Minecraft Java 26.4.1 with Fabric.

## [1.17.1](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.17.1) – 2026-12-29

### Boss fights and the stone tablet

- Guardians and throne bosses have 250 health solo. Each additional active fighter within 48 blocks adds 150 effective health. The health bar keeps its current percentage. Personal trial bosses have 180 health.
- Solo bosses start at 65% base damage and 80% attack speed. Both increase with group size. Each fallen guardian increases the remaining guardians’ base damage on the same path by 10% instead of 20%. Phase two begins at half health.
- A sound and a particle ring give one second of warning before special attacks. The boss pauses for 1.5 seconds afterwards. Total self-healing is capped at 15%. Solo bosses can only have one summoned minion nearby at a time.
- Activating seals and starting a trial at the altar no longer open the stone tablet’s status screen.

### Documentation and tools

- Project documentation is available in English and German. The repository now includes the Duelllabor tool for PvP simulations.

## [1.17.0](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.17.0) – 2026-12-20

### Throne of Eternity

- Solo winners are crowned immediately. In multiplayer, 60 seconds after the first victory, everyone gathers in a separate dimension with four starting gates.
- During the ten-second truce, choose whether to submit to the claimant or resist. Combat requires PvP.
- If the claimant falls, hold the throne alone for 15 seconds to win. The arena starts shrinking after five minutes.
- Wanderers who resist receive **Tur Tur’s blessing**, granting four extra hearts, six armor points and four extra melee damage.
- If a server restart interrupts the finale, a fresh countdown begins when the claimant comes back online.

At release, combat balance still awaited testing with real players.

## [1.16.4](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.16.4) – 2026-12-20

### Armor

- The **Crown of the Damned** now has a closed top. Soul cracks and runes leave the eyes clear at all six stages.
- The Bone path’s **Worldbreaker armor** now features a skull helmet, pale ribs and bony greaves against a dark background.

Armor stats are unchanged.

## [1.16.3](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.16.3) – 2026-12-19

- Updated the mod version from 1.16.2 to 1.16.3. Gameplay is unchanged.
- Added a local release script that builds the mod, runs GameTests and verifies the NAS copy using SHA-256.
