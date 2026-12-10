# 🎫 [BL-SZA-010] Purge `ModVersionGuard`, Isolate `ItemCountRenderer` Client Sidedness & Guard S2C Sync on `26.1.2`/`26.2`

- **Ticket ID**: `[BL-SZA-010]`
- **Category**: `[TECH_DEBT]`
- **Priority**: `[MEDIUM]`
- **Scope**: `Stack Size Adjuster v26.1.2`, `Stack Size Adjuster v26.2` (plus legacy anchor check across `1.20.1`–`1.21.11`)
- **Status**: `📌 DEFERRED`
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
   - [ ] `code_auditor.py` reports `0` criticals and `0` Suite 12 warnings on `Stack Size Adjuster v26.1.2` and `Stack Size Adjuster v26.2`.
   - [ ] `./gradlew.bat test build` passes on both anchors.
