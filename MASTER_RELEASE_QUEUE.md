# 🎛️ Master Release Queue: Instant Gratification — Stack Size Adjuster

> **Mod Project Master Ground-Truth Document**  
> **Modrinth ID**: `k73XOqgj` | **CurseForge ID**: `1599920` | **Lead SemVer**: `1.4.19`

---

## 📊 Multi-Version Release Matrix & Queue Status

| Target MC | Generational Era | Live on Platforms | Next Queued Version | Status & Cadence Action | Feature Highlights / Notes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **MC 26.3** | Modern Lead | `1.4.18+26.3` | `1.4.19+26.3` | 🟢 **Ready to Publish** | Fixed 26.3 `/give` crash (`BL-SZA-009`), dedicated-server sidedness, and `mavenLocal` POM. |
| **MC 26.2** | Modern Predecessor | `1.4.19+26.2` | `1.4.20+26.2` | 🟢 **Ready to Publish** | Purged `ModVersionGuard`, `client/` isolation, S2C & vanilla-client guards, Pillar 5 tests (`BL-SZA-010`). |
| **MC 26.1.2** | Modern Predecessor | `1.4.19+26.1.2` | `1.4.20+26.1.2` | 🟢 **Ready to Publish** | Purged `ModVersionGuard`, `client/` isolation, S2C & vanilla-client guards, Pillar 5 tests (`BL-SZA-010`). |
| **MC 1.21.11** | Legacy Anchor | `1.0.1+1.21.11` | `1.0.2+1.21.11` | 🟢 **Ready to Publish** | `client/` isolation, purged reflection, S2C & vanilla-client guards, Pillar 5 tests (`BL-SZA-010`). |
| **MC 1.21.1** | Legacy Anchor | `1.0.1+1.21.1` | `1.0.2+1.21.1` | 🟢 **Ready to Publish** | `client/` isolation, purged reflection, S2C & vanilla-client guards, Pillar 5 tests (`BL-SZA-010`). |
| **MC 1.20.1** | Legacy Anchor | `1.0.1+1.20.1` | `1.0.2+1.20.1` | 🟢 **Ready to Publish** | `client/` isolation, purged reflection, S2C & vanilla-client guards, Pillar 5 tests (`BL-SZA-010`). |

---

## 🏛️ Project Operating Rules & Architectural Invariants

1. **🏛️ Generational Era Separation**:
   - Modern Stream (`MC 26.x`) and Legacy Stream (`MC 1.20.1`, `MC 1.21.x`) operate with complete release autonomy under the 1 Jar 1 Version Law.
2. **📜 Subproject Changelog & Queue Segregation Law**:
   - Each version anchor subproject directory maintains its own dedicated `CHANGELOG.md` and `RELEASE_QUEUE.md` tracking solely that Minecraft version anchor with Strict Version Anchor Exclusivity.
