# 🎫 [BL-SZA-009] Fix MC `26.3` `ServerPlayer.drop` Signature, Purge `ModVersionGuard` & Clean `mavenLocal` POM (GitHub Issue #1)

- **Ticket ID**: `[BL-SZA-009]`
- **Category**: `[BUGFIX]`
- **Priority**: `[HIGH]`
- **Scope**: `Stack Size Adjuster v26.3` (`GiveCommandHelper.java`, `ModVersionGuard.java`, `gradle.properties`, `mavenLocal` POM unblocking `Potion Stacker Addon v26.3` `:runServer`)
- **Status**: `✅ RESOLVED` (`1.4.19+26.3`, `2026-12-10`)
- **Discovered By**: `Stage 4 Step 1 Live Verification during BL-WS-053 (2026-12-04)`
- **Reported By**: `@Sylxeria` via [GitHub Issue #1](https://github.com/Rifaditya/Instant-Gratification-stack-size-adjuster/issues/1)
- **Changelog Credit**: **Mandatory** in every anchor's `CHANGELOG.md` and `Doc/Develop/Changelogs/History.md` (`@Sylxeria`, GitHub Issue #1)
- **GitHub Reference**: [Issue #1](https://github.com/Rifaditya/Instant-Gratification-stack-size-adjuster/issues/1) | **Reporter**: `@Sylxeria`
- **Related Tickets**: [`BL-WS-053`](file:///e:/Minecraft%20Project/tickets/BL-WS-053.md)

---

## 🎯 1. Problem Statement & Verified Evidence

During headless compile and live `:runServer` testing in `BL-WS-053` and confirmed by `@Sylxeria` in [GitHub Issue #1](https://github.com/Rifaditya/Instant-Gratification-stack-size-adjuster/issues/1) (`/give @p Coal 1` crashes server tick loop on `26.3`):
```
java.lang.NoSuchMethodError: 'net.minecraft.world.entity.item.ItemEntity net.minecraft.server.level.ServerPlayer.drop(net.minecraft.world.item.ItemStack, boolean)'
    at knot//net.instantgratification.stacksizeadjuster.util.GiveCommandHelper.giveItem(GiveCommandHelper.java:43)
    at knot//net.minecraft.server.commands.GiveCommand.handler$ffd000$stack-size-adjuster$stacksizeadjuster$onGiveItem(GiveCommand.java:521)
```
1. `Stack Size Adjuster v26.3/src/main/java/net/instantgratification/stacksizeadjuster/util/GiveCommandHelper.java` lines `37` and `43` fail `:compileJava` on MC `26.3` with `error: no suitable method found for drop(ItemStack,boolean)` (`ServerPlayer.drop` requires `(ItemStack, boolean, Prediction)` in MC `26.3`, per [`ERR-20260926-005`](file:///e:/Minecraft%20Project/.agents/memory/errors/ERR_20260926_005.md)).
2. `code_auditor.py` flags obsolete `ModVersionGuard.java` + `gradle.properties:13` (`parchment_minecraft_version=26.3-snapshot-6`) and client imports in common/mixin classes across `26.1.2`/`26.2`/`26.3`.
3. Downstream `Potion Stacker Addon v26.3` fails `:runServer` `BOOT` because published `mavenLocal` `stack-size-adjuster-1.4.18+26.3.pom` still declares `yacl:3.9.5+26.2-fabric` + `modmenu:18.0.0-beta.1` at `<scope>runtime</scope>` and `fabric.mod.json` requires `item_clumps >= 1.0.18`.

---

## 🔧 2. Fix Blueprint, Anti-Goals & Definition of Done

1. Update `GiveCommandHelper.java:37,43` to pass `Prediction.PREDICTED` (`ERR-20260926-005`) or drop API cleanly on `26.3`, fix `ModVersionGuard` / snapshot tag (`BL-WS-001`/`ERR-20261018-001`), and verify `./gradlew.bat test build publishToMavenLocal --no-daemon --console=plain` under single-ticket SemVer discipline so `Potion Stacker Addon v26.3` `:runServer` boots natively.
2. **🚫 Anti-Goals**:
   - ❌ Do NOT bundle `BL-SZA-007` stew stacking or `BL-SZA-003` GUI migration into this compile hotfix.
   - ❌ Do NOT restore `runtimeOnly` YACL or ModMenu into `build.gradle`.
   - ❌ Do NOT skip pre-step SemVer bump or 5-Point distribution.
3. **✅ Definition of Done**:
   - [x] `/give @p Coal 1` (and oversized `/give`) executes cleanly on MC `26.3` without `NoSuchMethodError`.
   - [x] `ModVersionGuard` and `parchment_minecraft_version` snapshot debt purged; clean `mavenLocal` POM unblocks `Potion Stacker Addon v26.3`.
   - [x] `./gradlew.bat test build publishToMavenLocal --no-daemon --console=plain` passes.
   - [x] Community reporter (`@Sylxeria`) explicitly credited in `CHANGELOG.md` and `Doc/Develop/Changelogs/History.md`.

---

## 🏷️ 3. GitHub Triage & Pickup / Resolution Drafts

- **Assignee**: `Rifaditya` | **Labels**: `bug`, `in progress`
- **Pickup Reply Draft** (strictly zero emojis):
  > Hi @Sylxeria, thanks for reporting this `/give` crash on 26.3 and sharing the stack trace.
  >
  > I've confirmed the `ServerPlayer.drop` signature change in 26.3 and linked your report to my tracking ticket `[BL-SZA-009]`. I'm updating `GiveCommandHelper` to use the new 26.3 overload and will post an update here once the patched build is live.
- **Resolution Reply Draft** (strictly zero emojis, hold until public release is verified live):
  > Hi @Sylxeria, here is an update on this issue:
  >
  > ### Why This Happened (Root Cause)
  > In Minecraft 26.3, Mojang updated `ServerPlayer.drop` to require an additional `Prediction` parameter, which caused `GiveCommandHelper.giveItem` to throw `NoSuchMethodError` when running `/give`.
  >
  > ### The Fix Implemented
  > I updated `GiveCommandHelper` to invoke the 26.3 `ServerPlayer.drop(..., Prediction)` overload and verified `/give` in live server testing.
  >
  > ### Release & Testing
  > The patch is included in version `{version}+26.3` and you have been credited in the changelog notes. It is now live on Modrinth and CurseForge.
