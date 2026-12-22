# Changelog

## [1.5.0+26.1.2] - 2026-12-22

### Added
- I added built-in data-driven stew and soup stacking via the `#stack-size-adjuster:stews` item tag (`minecraft:mushroom_stew`, `minecraft:rabbit_stew`, `minecraft:beetroot_soup`, `minecraft:suspicious_stew`, plus optional `#c:foods/soup`).
- I added the `stack-size-adjuster:stew_limit` GameRule, `stewLimit` JSON config option (default `16`), YACL GUI field, and 4-integer S2C `StackSizeLimitSyncPayload` synchronization.
- I added a soft startup warning if legacy `stew-stacker-addon` is still installed so players can remove it safely without crashes.

## [1.4.20+26.1.2] - 2026-12-22

### Fixed

- Removed obsolete `ModVersionGuard` and its startup check.
- Relocated `ItemCountRenderer`, `ModMenuIntegration`, and `YaclScreenHelper` into `client/` with `@Environment(EnvType.CLIENT)` to keep dedicated servers strictly side-safe.
- Guarded optional S2C `StackSizeLimitSyncPayload` sends with `ServerPlayNetworking.canSend(...)` so unmodded vanilla clients can join cleanly.
- Switched `/give` feedback messages to `Component.translatableWithFallback(...)`, fixed the multi-player success key, and added an early guard for non-positive counts or empty player lists while preserving MC 26.1.2's `ServerPlayer.drop(ItemStack, boolean)` call.

## [1.4.19+26.1.2]

### Added

- Initial MC 26.1.2 Release.
- Parity with 1.4.19+26.2 feature set (`#c:stack_size_exempt` conventional tag, soft-suggests item-clumps).
