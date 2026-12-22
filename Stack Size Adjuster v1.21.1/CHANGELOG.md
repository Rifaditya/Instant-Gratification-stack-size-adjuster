# Changelog

## [1.1.0+1.21.1] - 2026-12-22

### Added
- I folded stew and soup stacking directly into Stack Size Adjuster via `#stack-size-adjuster:stews` (`minecraft:mushroom_stew`, `minecraft:rabbit_stew`, `minecraft:beetroot_soup`, `minecraft:suspicious_stew`, plus optional `#c:foods/soup`).
- I added the `stack-size-adjuster:stew_limit` GameRule, `stewLimit` JSON config option (default `16`), and 4-integer S2C `StackSizeLimitSyncPayload` synchronization.
- I added `PlayerMixin` to safely drop the empty bowl at the player's feet when eating from a stacked stew with a full inventory on 1.21.1.
- I added a soft startup warning if legacy `stew-stacker-addon` is still installed.

## [1.0.2+1.21.1] - 2026-12-22

### Fixed

- Isolated `ItemCountRenderer` and `ModMenuIntegration` inside `client/` with `@Environment(EnvType.CLIENT)` to prevent dedicated-server classloading errors.
- Removed unused `Class.forName` reflection from `ModMenuIntegration`.
- Guarded optional S2C sync packets with `ServerPlayNetworking.canSend(...)` so unmodded vanilla clients can join without errors.
- Replaced bare `Component.translatable(...)` calls in `StackSizeAdjusterFabric` and `GiveCommandHelper` with `Component.translatableWithFallback(...)`, fixed the multi-player `/give` success key, and added an early guard for non-positive counts or empty player lists.

## [1.0.1+1.21.1]

### Added

- Dasik Library Integration (DynamicGameRuleManager, SocialLinks).

## [1.0.0+1.21.1]

### Added

- Initial MC 1.21.1 Release. Java 21 Loom 1.10.2 port with DataComponents unclamp and CustomPacketPayload networking.
