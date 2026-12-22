# Stack Size Adjuster Developer History

## [1.4.20+26.1.2 / 1.4.20+26.2 / 1.0.2+1.20.1 / 1.0.2+1.21.1 / 1.0.2+1.21.11] - 2026-12-22 (`BL-SZA-010`)
- **Scope**: `v26.1.2`, `v26.2`, `v1.20.1`, `v1.21.1`, `v1.21.11` (all 6 anchors now green)
- **Summary**: Purged obsolete `ModVersionGuard` on `26.1.2`/`26.2` and unused `Class.forName` reflection on `1.20.1`/`1.21.1`/`1.21.11`; isolated `ItemCountRenderer`, `ModMenuIntegration`, and `YaclScreenHelper` into `client/` with `@Environment(EnvType.CLIENT)`; guarded optional S2C sync packets with `ServerPlayNetworking.canSend(...)`; replaced bare `Component.translatable(...)` with `Component.translatableWithFallback(...)` and fixed multi-player `/give` key + early count/empty-players guard (preserving `player.drop(..., false)` on all 5 anchors); added `MavenCentralLWJGL` on `v26.2`, DSRL-1.0 manifest metadata, fixed `v26.2` archive path, added Modrinth profile deploys, and added Pillar 5 JUnit 5 tests. Verified: `42/42` tests passing across 5 anchors (`9+9+8+8+8`), `code_auditor.py` `0` criticals / `0` warnings on all 6 anchors, and `verify_vanilla_join.py` Layer 1 `10/10 PASS` (`0/0`) on all 5 built anchors.

## [1.4.19+26.3] - 2026-12-10 (`BL-SZA-009`)
- **Reported By**: `@Sylxeria` on [GitHub Issue #1](https://github.com/Rifaditya/Instant-Gratification-stack-size-adjuster/issues/1)
- **Scope**: `Stack Size Adjuster v26.3`
- **Summary**: Fixed `/give` `NoSuchMethodError` (`ServerPlayer.drop` signature shift -> `createItemStackToDrop` + `addFreshEntity`), relocated client GUI/renderer classes into `client/` (`@Environment(EnvType.CLIENT)`), purged obsolete `ModVersionGuard` and `parchment_minecraft_version=26.3-snapshot-6`, guarded optional `StackSizeLimitSyncPayload` sends for unmodded vanilla clients, republished clean `mavenLocal` POM, and verified with `9/9` JUnit 5 tests, `code_auditor.py` (`0` criticals / `0` warnings), and live headless MC `26.3` vanilla-join + `/give` execution.
