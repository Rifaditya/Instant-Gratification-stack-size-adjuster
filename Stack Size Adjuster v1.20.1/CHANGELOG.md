# Changelog

## [1.0.2+1.20.1] - 2026-12-22

### Fixed

- Isolated `ItemCountRenderer` and `ModMenuIntegration` inside `client/` with `@Environment(EnvType.CLIENT)` to prevent dedicated-server classloading errors.
- Removed unused `Class.forName` reflection from `ModMenuIntegration`.
- Guarded optional S2C sync packets with `ServerPlayNetworking.canSend(...)` so unmodded vanilla clients can join without errors.
- Replaced bare `Component.translatable(...)` calls in `StackSizeAdjusterFabric` and `GiveCommandHelper` with `Component.translatableWithFallback(...)`, and added an early guard for non-positive counts or empty player lists in `/give`.

## [1.0.1+1.20.1]

### Added

- Dasik Library Integration (DynamicGameRuleManager, SocialLinks).

## [1.0.0+1.20.1]

### Added

- Initial MC 1.20.1 Release. Java 17 Ground-zero port with Item/ItemStack getMaxStackSize injection and PacketByteBuf networking.
