# 📋 Stack Size Adjuster (MC 26.1.2) Release Queue & Backlog

This file tracks release candidates for Minecraft 26.1.2.

## 🚀 Published & Backlog Queue

- [ ] **1.5.0+26.1.2** - **Built-In Data-Driven Stew Stacking (`BL-SZA-007`):** Added `#stack-size-adjuster:stews` item tag (`mushroom_stew`, `rabbit_stew`, `beetroot_soup`, `suspicious_stew`, optional `#c:foods/soup`), `stew_limit` GameRule & JSON/YACL setting (default `16`), 4-int S2C `StackSizeLimitSyncPayload`, soft co-install warning for `stew-stacker-addon`, and 5-pillar JUnit 5 tests (`11/11` passing).
- [x] **1.4.20+26.1.2** - **Purge `ModVersionGuard`, Client Sidedness Isolation & Vanilla-Client Compatibility (BL-SZA-010):** Deleted obsolete `ModVersionGuard` and its startup call, relocated `ItemCountRenderer`, `ModMenuIntegration`, and `YaclScreenHelper` into `client/` (`@Environment(EnvType.CLIENT)`), guarded optional S2C `StackSizeLimitSyncPayload` sends with `ServerPlayNetworking.canSend(...)`, updated `GiveCommandHelper` to use `Component.translatableWithFallback(...)` while preserving 2-arg `player.drop(..., false)` and fixing the multi-player success key, added DSRL-1.0 manifest metadata and Modrinth profile deploy, added Pillar 5 JUnit 5 tests (`9/9` passing), and republished clean `mavenLocal` POM.
- [x] **`1.4.19+26.1.2`** (2026-09-23) - Initial MC 26.1.2 Release. - Parity with 1.4.19+26.2 feature set (#c:stack_size_exempt conventional tag, soft-suggests item-clumps).
