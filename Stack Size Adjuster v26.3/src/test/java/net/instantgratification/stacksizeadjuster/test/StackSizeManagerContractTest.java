package net.instantgratification.stacksizeadjuster.test;

import net.instantgratification.stacksizeadjuster.config.StackSizeConfig;
import net.instantgratification.stacksizeadjuster.util.CustomStackSizeOverride;
import net.instantgratification.stacksizeadjuster.util.StackSizeManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Behavioral & Edge-Case Tests for StackSizeManager and StackSizeConfig.
 */
public class StackSizeManagerContractTest {

    @AfterEach
    void resetLimits() {
        StackSizeManager.setClientLimits(64, 16, 1);
    }

    @Test
    @DisplayName("Category limits scale 64/16/1 items and guard non-positive inputs")
    void testModifiedStackSizesAndNegativeBoundaries() {
        StackSizeManager.setClientLimits(512, 64, 16);

        assertEquals(512, StackSizeManager.getModifiedStackSize(null, 64));
        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 16));
        assertEquals(16, StackSizeManager.getModifiedStackSize(null, 1));
        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 32));
        assertEquals(8, StackSizeManager.getModifiedStackSize(null, 8));

        // Negative boundary: zero/negative original counts must pass through untouched
        assertEquals(0, StackSizeManager.getModifiedStackSize(null, 0));
        assertEquals(-5, StackSizeManager.getModifiedStackSize(null, -5));

        // Fail-safe guard: setting 0/negative limit must never return <= 0 (prevents LootTable infinite loop)
        StackSizeManager.setClientLimits(0, -10, 0);
        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 64));
        assertEquals(16, StackSizeManager.getModifiedStackSize(null, 16));
        assertEquals(1, StackSizeManager.getModifiedStackSize(null, 1));
    }

    @Test
    @DisplayName("CustomStackSizeOverride takes precedence when >= 0 and falls through on < 0")
    void testCustomOverridePriority() {
        StackSizeManager.setClientLimits(256, 32, 4);

        // Register deterministic override that returns -1 for 64-stack items and 99 for 16-stack items while active
        java.util.concurrent.atomic.AtomicBoolean active = new java.util.concurrent.atomic.AtomicBoolean(true);
        CustomStackSizeOverride override = (item, original) -> (active.get() && original == 16) ? 99 : -1;
        StackSizeManager.registerOverride(override);
        try {
            assertEquals(256, StackSizeManager.getModifiedStackSize(null, 64));
            assertEquals(99, StackSizeManager.getModifiedStackSize(null, 16));
        } finally {
            active.set(false);
        }
    }

    @Test
    @DisplayName("StackSizeConfig loads defaults, survives corrupt/partial JSON, and saves round-trip")
    void testConfigPersistenceAndCorruptionFallback(@TempDir Path tempDir) throws IOException {
        Path cfgFile = tempDir.resolve("stack-size-adjuster.json");
        Files.writeString(cfgFile, "{ broken json !!!", StandardCharsets.UTF_8);

        StackSizeConfig.load(tempDir);
        StackSizeConfig cfg = StackSizeConfig.get();
        assertEquals(128, cfg.items64Limit);
        assertEquals(32, cfg.items16Limit);
        assertEquals(1, cfg.items1Limit);
        assertEquals(8, cfg.maxDropEntities);

        cfg.items64Limit = 999;
        StackSizeConfig.save();
        String saved = Files.readString(cfgFile, StandardCharsets.UTF_8);
        assertTrue(saved.contains("999"), "Saved JSON must persist updated items64Limit");

        // Partial JSON missing fields should keep sane defaults
        Files.writeString(cfgFile, "{\"items16Limit\": 48}", StandardCharsets.UTF_8);
        StackSizeConfig.load(tempDir);
        assertEquals(48, StackSizeConfig.get().items16Limit);
    }

    @Test
    @DisplayName("Concurrent reads and limit updates never produce non-positive stack sizes")
    void testConcurrentLimitReads() throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                final int idx = t;
                tasks.add(() -> {
                    for (int i = 0; i < 200; i++) {
                        if (idx % 2 == 0) {
                            StackSizeManager.setClientLimits(128 + i, 32, 1);
                        }
                        int v = StackSizeManager.getModifiedStackSize(null, 64);
                        if (v <= 0) {
                            return false;
                        }
                    }
                    return true;
                });
            }
            for (Future<Boolean> f : pool.invokeAll(tasks)) {
                assertTrue(f.get());
            }
        }
    }
}
