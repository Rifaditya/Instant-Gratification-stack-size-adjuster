# 📋 Stack Size Adjuster (MC 1.20.1) Release Queue & Backlog

This file tracks release candidates for Minecraft 1.20.1.

## 🚀 Published & Backlog Queue

- [ ] **1.1.0+1.20.1** - **Built-In Data-Driven Stew Stacking (`BL-SZA-007`):** Added `#stack-size-adjuster:stews` item tag (`mushroom_stew`, `rabbit_stew`, `beetroot_soup`, `suspicious_stew`, optional `#c:foods/soup`), `stew_limit` GameRule & JSON config (default `16`), 4-int S2C sync, `BowlFoodItemMixin` & `SuspiciousStewItemMixin` for safe single-bowl return, soft co-install warning for `stew-stacker-addon`, and 5-pillar JUnit 5 tests (`11/11` passing).
- [x] **1.0.2+1.20.1** - **Dedicated-Server Sidedness, Reflection Cleanup & Vanilla-Client Compatibility (BL-SZA-010):** Moved `ItemCountRenderer` and `ModMenuIntegration` to `client/` (`@Environment(EnvType.CLIENT)`), removed unused `Class.forName` reflection in `ModMenuIntegration`, guarded optional S2C packet sends with `ServerPlayNetworking.canSend(...)`, replaced bare `Component.translatable(...)` calls with `Component.translatableWithFallback(...)`, added DSRL-1.0 manifest metadata, and added Pillar 5 JUnit 5 contract tests (`8/8` passing).
- [x] **`1.0.1+1.20.1`** (2026-09-24) - Dasik Library Integration (DynamicGameRuleManager, SocialLinks)
- [x] **`1.0.0+1.20.1`** (2026-09-23) - Initial MC 1.20.1 Release. - Java 17 Ground-zero port with Item/ItemStack getMaxStackSize injection and PacketByteBuf networking.
