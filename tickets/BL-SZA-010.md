# 🎫 [BL-SZA-010] Purge `ModVersionGuard`, Isolate `ItemCountRenderer` Client Sidedness & Guard S2C Sync on `26.1.2`/`26.2`

- **Ticket ID**: `[BL-SZA-010]`
- **Category**: `[TECH_DEBT]`
- **Priority**: `[MEDIUM]`
- **Scope**: `Stack Size Adjuster v26.1.2`, `Stack Size Adjuster v26.2`, `Stack Size Adjuster v1.20.1`, `Stack Size Adjuster v1.21.1`, `Stack Size Adjuster v1.21.11` (all 6 anchors verified green)
- **Status**: `✅ RESOLVED` (`2026-12-22` — **queued `[ ]` in each anchor's `RELEASE_QUEUE.md`, not yet published live**)
- **Discovered By**: `Code Audit Parity Check during BL-SZA-009 (2026-12-10)`

---

## 🎯 1. Problem Statement & Verified Evidence

Running `code_auditor.py` on `Stack Size Adjuster v26.2` during `BL-SZA-009` revealed the remaining pre-`26.3` anchors still carry the same dedicated-server sidedness and legacy guard issues fixed in `1.4.19+26.3`:
1. Obsolete `util/ModVersionGuard.java` + `StackSizeAdjusterFabric.java:36` `ModVersionGuard.checkClass(...)` call (`5` criticals).
2. Client imports in common packages (`config/YaclScreenHelper.java`, `util/ItemCountRenderer.java` — `3` criticals).
3. Missing `ServerPlayNetworking.canSend(...)` guard around S2C `StackSizeLimitSyncPayload` sends (`StackSizeAdjusterFabric.java`, `StackSizeManager.java`) and bare `Component.translatable(...)` in `GiveCommandHelper.java` (`4` Suite 12 warnings).

---

## 🔧 2. Fix Blueprint, Anti-Goals & Definition of Done

1. Relocate `ItemCountRenderer`, `ModMenuIntegration`, and `YaclScreenHelper` (unless superseded by `BL-SZA-003`) to `client/` with `@Environment(EnvType.CLIENT)`, purge `ModVersionGuard`, guard optional S2C packet sends with `ServerPlayNetworking.canSend(...)`, and add Pillar 5 JUnit 5 tests across `26.1.2` and `26.2` (keep `GiveCommandHelper`'s `player.drop(..., false)` intact on `26.1.2`/`26.2`).
2. **🚫 Anti-Goals**:
   - ❌ Do NOT change `ServerPlayer.drop(ItemStack, boolean)` on `26.1.2` or `26.2` (the `Prediction` overload only exists on `26.3+`).
   - ❌ Do NOT skip pre-step SemVer bump (`1.4.20+26.1.2` / `1.4.20+26.2`) or 5-Point distribution.
3. **✅ Definition of Done**:
   - [x] `code_auditor.py` reports `0` criticals and `0` Suite 12 warnings on all 6 anchors (`v1.20.1`, `v1.21.1`, `v1.21.11`, `v26.1.2`, `v26.2`, `v26.3`; only pre-existing `YaclScreenHelper` tech-debt advisory on `26.1.2`/`26.2`/`26.3`, tracked by `BL-SZA-003`).
   - [x] `./gradlew.bat test build` passes on all 5 modified anchors (`42/42` JUnit 5 tests passing; `publishToMavenLocal` completed on `v26.1.2` and `v26.2`).
   - [x] `verify_vanilla_join.py --include-dasik-lib` Layer 1 passes `10/10` (`Critical: 0, Warnings: 0`) on all 5 built anchors.

## ✅ 3. Verification Record (`2026-12-22`)

| Anchor | Version | Size (B) | SHA-256 | JUnit 5 Tests | Audit | Layer 1 Vanilla Join |
| :--- | :--- | :---: | :--- | :---: | :---: | :---: |
| `v1.20.1` | `1.0.2+1.20.1` | `88540` | `B1426A835EACBE832806494337770D81CDF651610DA9865EAD320F6C3534AE23` | `8/8` | `0` C / `0` W / `0` TD | `10/10 PASS` |
| `v1.21.1` | `1.0.2+1.21.1` | `91392` | `C40D831038B91E46B18227C1801870B3BA5DA1A14C543E0E9D9E10605CA52B46` | `8/8` | `0` C / `0` W / `0` TD | `10/10 PASS` |
| `v1.21.11` | `1.0.2+1.21.11` | `90566` | `600BC58D69A18D914B529F45D5530A45394912E0864B71DFB851BDA80A6C3994` | `8/8` | `0` C / `0` W / `0` TD | `10/10 PASS` |
| `v26.1.2` | `1.4.20+26.1.2` | `67143` | `852DBF344D7BFD63CC8CE78ECC8F71FFC13A8B8BD60CF8D8105E3C705BD49DD9` | `9/9` | `0` C / `0` W / `1` TD | `10/10 PASS` |
| `v26.2` | `1.4.20+26.2` | `67139` | `2CA0D6917ABF8737D333BC3F60A519CAAF40216B7A07CD0E8B1125E22D1C872F` | `9/9` | `0` C / `0` W / `1` TD | `10/10 PASS` |
| `v26.3` | `1.4.19+26.3` *(prior)* | — | *(BL-SZA-009)* | — | `0` C / `0` W / `1` TD | — |

- All 5 new JARs synced to local `Archive Jar of all versions/MC <ver>`, Release Hub `archives/Stack Size Adjuster`, External Vault `D:/Minecraft Mod Archive Jars/Stack Size Adjuster`, Modrinth App profiles, and Discord `#early-access-builds` (via Gradle auto-sync).
- `v26.2/build.gradle` additionally gained the `MavenCentralLWJGL` repository guard to resolve `org.lwjgl:lwjgl-freetype:3.4.1-mojang-2.15.0.3` and fixed its local archive path (`../Archive Jar of all versions/MC ${mcVer}`).
