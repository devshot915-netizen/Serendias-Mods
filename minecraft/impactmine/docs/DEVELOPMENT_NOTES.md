# Development Notes

## 3×3 orientation

The server records the hit face through Fabric's `AttackBlockCallback`. The plane is perpendicular to that face:

- Top/bottom face: X/Z plane.
- North/south face: X/Y plane.
- East/west face: Y/Z plane.

A pitch-based fallback is used if no matching attack-face record is available.

## Breaking extra blocks

The eight neighbor positions are passed through `ServerPlayerInteractionManager.tryBreakBlock` instead of being set to air directly. This reuses the server's normal break route for drops, XP, durability, tool checks and Fabric block-break integrations.

A per-player recursion guard prevents secondary block-break callbacks from starting another 3×3 operation.

## MVP safety filters

- Skip air and negative-hardness blocks.
- Skip block entities to protect chests, furnaces, shulker boxes and other special blocks.
- Only consider blocks in `minecraft:pickaxe_mineable`.
- Check that the player can harvest each candidate; the interaction manager then performs the actual break.

## Villager source

The enchantment is appended (without replacing existing entries) to `minecraft:tradeable`, used by ordinary Librarian enchanted-book trades.

For the experimental Villager Trade Rebalance, it is also appended to all seven `minecraft:trades/<biome>_common` tags. It is intentionally not added to `minecraft:in_enchanting_table`; Librarians are the intended survival source.

## Audio

The first pass layers two vanilla sound events at the center block and adds critical particles. A fully original OGG sound is planned for a later audio-polish milestone.
