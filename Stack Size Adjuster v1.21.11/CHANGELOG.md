# Changelog

## [1.1.0+1.21.11] - 2026-12-22

### Added
- I folded stew and soup stacking directly into Stack Size Adjuster via `#stack-size-adjuster:stews` (`minecraft:mushroom_stew`, `minecraft:rabbit_stew`, `minecraft:beetroot_soup`, `minecraft:suspicious_stew`, plus optional `#c:foods/soup`).
- I added the `stack-size-adjuster:stew_limit` GameRule, `stewLimit` JSON config option (default `16`), and 4-integer S2C `StackSizeLimitSyncPayload` synchronization.
- I added a soft startup warning if legacy `stew-stacker-addon` is still installed.

## [1.0.2+1.21.11] - 2026-12-22

### Fixed

- Isolated `ItemCountRenderer` and `ModMenuIntegration` inside `client/` with `@Environment(EnvType.CLIENT)` to prevent dedicated-server classloading errors.
- Removed unused `Class.forName` reflection from `ModMenuIntegration`.
- Guarded optional S2C sync packets with `ServerPlayNetworking.canSend(...)` so unmodded vanilla clients can join without errors.
- Replaced bare `Component.translatable(...)` calls in `GiveCommandHelper` with `Component.translatableWithFallback(...)`, fixed the multi-player `/give` success key, and added an early guard for non-positive counts or empty player lists.

## [1.0.1+1.21.11]

### Added

- Dasik Library Integration (DynamicGameRuleManager, SocialLinks).

## [1.0.0+1.21.11]

### Added

- Initial MC 1.21.11 Release. Ground-zero port with DataComponents MAX_STACK_SIZE unclamp, StreamCodec networking, and compact count rendering.
