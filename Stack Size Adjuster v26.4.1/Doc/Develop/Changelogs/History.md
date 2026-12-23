# Stack Size Adjuster (MC 26.3) Developer History

## [1.4.19+26.3] - 2026-12-10 (`BL-SZA-009`)
- **Reported By**: `@Sylxeria` on [GitHub Issue #1](https://github.com/Rifaditya/Instant-Gratification-stack-size-adjuster/issues/1)
- **Root Cause**: MC `26.3` removed `ServerPlayer.drop(ItemStack, boolean)` (requiring `Prediction` or `createItemStackToDrop`), causing `GiveCommandHelper.giveItem` to throw `NoSuchMethodError` on `/give`. Additionally, `YaclScreenHelper`, `ModMenuIntegration`, and `ItemCountRenderer` sat in common packages with `net.minecraft.client.*` imports, `ModVersionGuard` + `26.3-snapshot-6` remained in `StackSizeAdjusterFabric` / `gradle.properties`, S2C `StackSizeLimitSyncPayload` lacked `ServerPlayNetworking.canSend(...)` guards, and the prior `1.4.18+26.3` `mavenLocal` POM carried runtime `yacl`/`modmenu` entries.
- **Changes**:
  - Updated `GiveCommandHelper` to use `player.createItemStackToDrop(..., false, false)` + `drop.level().addFreshEntity(drop)`, `Component.translatableWithFallback(...)`, and `commands.give.success.multiple`.
  - Relocated `YaclScreenHelper`, `ModMenuIntegration`, and `ItemCountRenderer` to `net.instantgratification.stacksizeadjuster.client` (`@Environment(EnvType.CLIENT)`), updated `fabric.mod.json` and `GuiGraphicsExtractorMixin`, deleted `ModVersionGuard.java`, removed `parchment_*` snapshot properties, and guarded S2C `StackSizeLimitSyncPayload` sends with `ServerPlayNetworking.canSend`.
  - Added `StackSizeAdjusterSidednessContractTest` (`5` tests) and `StackSizeManagerContractTest` (`4` tests) with JUnit 5, rebuilt + deployed `1.4.19+26.3` across all archive points, published clean `1.4.19+26.3` POM to `mavenLocal`, and verified live `/give` + vanilla join on MC `26.3`.
