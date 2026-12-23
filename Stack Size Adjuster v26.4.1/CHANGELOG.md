# Changelog

## [1.5.0+26.3] - 2026-12-22

### Added
- I added built-in data-driven stew and soup stacking via the `#stack-size-adjuster:stews` item tag (`minecraft:mushroom_stew`, `minecraft:rabbit_stew`, `minecraft:beetroot_soup`, `minecraft:suspicious_stew`, plus optional `#c:foods/soup`).
- I added the `stack-size-adjuster:stew_limit` GameRule, `stewLimit` JSON config option (default `16`), YACL GUI field, and 4-integer S2C `StackSizeLimitSyncPayload` synchronization.
- I added `#c:stack_size_exempt` tag support for full parity with the other version anchors, plus a soft startup warning if legacy `stew-stacker-addon` is still installed.
- I added DSRL-1.0 manifest metadata to the built JAR.

## [1.4.19+26.3] - 2026-12-10

### Fixed
- **MC 26.3 `/give` Drop Crash (`GiveCommandHelper`)** *(Reported by @Sylxeria on GitHub Issue #1)*: Replaced the removed 2-argument `ServerPlayer.drop(ItemStack, boolean)` calls in `GiveCommandHelper.giveItem` with Minecraft `26.3`'s `ServerPlayer.createItemStackToDrop(..., false, false)` + `addFreshEntity(...)` flow, resolving the `NoSuchMethodError` server tick crash on `/give`, fixing plural feedback translation (`commands.give.success.multiple`), and adding `Component.translatableWithFallback(...)` for vanilla clients.
- **Dedicated-Server Sidedness Isolation & Vanilla-Client Payload Guard**: Relocated client-only `YaclScreenHelper`, `ModMenuIntegration`, and `ItemCountRenderer` classes into `net.instantgratification.stacksizeadjuster.client` with `@Environment(EnvType.CLIENT)`, removed obsolete `ModVersionGuard` reflection checks, purged the `26.3-snapshot-6` Parchment tag from `gradle.properties`, and guarded S2C `StackSizeLimitSyncPayload` packets with `ServerPlayNetworking.canSend(...)` on join and GameRule updates.
- **Clean `mavenLocal` Dependency Metadata**: Rebuilt `stack-size-adjuster:1.4.19+26.3` with compile-only optional GUI dependencies so downstream addons no longer inherit `yacl` or `modmenu` at runtime scope.

## [1.4.18+26.3] - 2026-09-14

### Added
- **Minecraft 26.3 Port**: Initial release supporting Minecraft 26.3 snapshot-6.
- **Dependency Upgrades**: Compiled against Fabric Loader 0.19.3, Fabric API 0.156.1+26.3, and DasikLibrary 1.8.39.
- **Java 25 Baseline**: Upgraded toolchain and execution target to Java 25.
