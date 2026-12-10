# Stack Size Adjuster Developer History

## [1.4.19+26.3] - 2026-12-10 (`BL-SZA-009`)
- **Reported By**: `@Sylxeria` on [GitHub Issue #1](https://github.com/Rifaditya/Instant-Gratification-stack-size-adjuster/issues/1)
- **Scope**: `Stack Size Adjuster v26.3`
- **Summary**: Fixed `/give` `NoSuchMethodError` (`ServerPlayer.drop` signature shift -> `createItemStackToDrop` + `addFreshEntity`), relocated client GUI/renderer classes into `client/` (`@Environment(EnvType.CLIENT)`), purged obsolete `ModVersionGuard` and `parchment_minecraft_version=26.3-snapshot-6`, guarded optional `StackSizeLimitSyncPayload` sends for unmodded vanilla clients, republished clean `mavenLocal` POM, and verified with `9/9` JUnit 5 tests, `code_auditor.py` (`0` criticals / `0` warnings), and live headless MC `26.3` vanilla-join + `/give` execution.
