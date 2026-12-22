# 📋 Stack Size Adjuster (MC 26.3) Release Queue & Backlog

This file tracks release candidates for Minecraft 26.3.

## 🚀 Published & Backlog Queue

- [ ] **1.5.0+26.3** - **Built-In Data-Driven Stew Stacking (`BL-SZA-007`):** Added `#stack-size-adjuster:stews` item tag (`mushroom_stew`, `rabbit_stew`, `beetroot_soup`, `suspicious_stew`, optional `#c:foods/soup`), `stew_limit` GameRule & JSON/YACL setting (default `16`), `#c:stack_size_exempt` parity with `v1.20.1`–`v26.2`, 4-int S2C `StackSizeLimitSyncPayload`, soft co-install warning for `stew-stacker-addon`, DSRL-1.0 manifest metadata, and 5-pillar JUnit 5 tests (`11/11` passing).
- [ ] **1.4.19+26.3** - **MC 26.3 `/give` Drop Crash Fix, Dedicated-Server Sidedness Isolation & Clean `mavenLocal` POM (BL-SZA-009):** Replaced removed 2-argument `ServerPlayer.drop` calls in `GiveCommandHelper` with `createItemStackToDrop` + `addFreshEntity`, relocated client GUI/renderer classes into `client/`, purged `ModVersionGuard` and `26.3-snapshot-6`, guarded S2C sync packets for vanilla clients, added 5-pillar JUnit 5 verification + live `/give` server testing, and republished clean `mavenLocal` POM *(Reported by @Sylxeria on GitHub Issue #1)*.
- [x] **`1.4.18+26.3`** (2026-09-14) - Initial Minecraft 26.3 Release. - Ported Stack Size Adjuster to Minecraft 26.3 snapshot-6, targeting Fabric Loader 0.19.3, Fabric API 0.156.1+26.3, and DasikLibrary 1.8.39.
