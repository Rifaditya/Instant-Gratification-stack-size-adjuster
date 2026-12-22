package net.instantgratification.stacksizeadjuster.test;

import net.instantgratification.stacksizeadjuster.config.StackSizeConfig;
import net.instantgratification.stacksizeadjuster.util.CustomStackSizeOverride;
import net.instantgratification.stacksizeadjuster.util.StackSizeManager;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 5-Pillar Behavioral & Edge-Case Tests for StackSizeManager and StackSizeConfig.
 */
public class StackSizeManagerContractTest {

    @BeforeAll
    static void setupMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @AfterEach
    void resetLimits() {
        StackSizeManager.setClientLimits(64, 16, 1, 16);
    }

    @SuppressWarnings("unchecked")
    private static Set<TagKey<Item>> readBoundTags(Holder.Reference<Item> holder) throws Exception {
        Field tagsField = Holder.Reference.class.getDeclaredField("tags");
        tagsField.setAccessible(true);
        return (Set<TagKey<Item>>) tagsField.get(holder);
    }

    private static void bindTags(Holder.Reference<Item> holder, Collection<TagKey<Item>> tags) throws Exception {
        if (tags == null) {
            Field tagsField = Holder.Reference.class.getDeclaredField("tags");
            tagsField.setAccessible(true);
            tagsField.set(holder, null);
            return;
        }
        Method bindTags = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class);
        bindTags.setAccessible(true);
        bindTags.invoke(holder, tags);
    }

    @Test
    @DisplayName("Category limits scale 64/16/1 items and guard non-positive inputs")
    void testModifiedStackSizesAndNegativeBoundaries() {
        StackSizeManager.setClientLimits(512, 64, 16, 16);

        assertEquals(512, StackSizeManager.getModifiedStackSize(null, 64));
        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 16));
        assertEquals(16, StackSizeManager.getModifiedStackSize(null, 1));
        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 32));
        assertEquals(8, StackSizeManager.getModifiedStackSize(null, 8));

        // Negative boundary: zero/negative original counts must pass through untouched
        assertEquals(0, StackSizeManager.getModifiedStackSize(null, 0));
        assertEquals(-5, StackSizeManager.getModifiedStackSize(null, -5));

        // Fail-safe guard: setting 0/negative limit must never return <= 0 (prevents LootTable infinite loop)
        StackSizeManager.setClientLimits(0, -10, 0, 0);
        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 64));
        assertEquals(16, StackSizeManager.getModifiedStackSize(null, 16));
        assertEquals(1, StackSizeManager.getModifiedStackSize(null, 1));
    }

    @Test
    @DisplayName("CustomStackSizeOverride takes precedence when >= 0 and falls through on < 0")
    void testCustomOverridePriority() {
        StackSizeManager.setClientLimits(256, 32, 4, 16);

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
    @DisplayName("Pillar 3: StackSizeConfig defaults, round-trip, stews tag, lang, and YACL bindings")
    void testConfigPersistenceAndResourceSync(@TempDir Path tempDir) throws IOException {
        Path cfgFile = tempDir.resolve("stack-size-adjuster.json");
        Files.writeString(cfgFile, "{ broken json !!!", StandardCharsets.UTF_8);

        StackSizeConfig.load(tempDir);
        StackSizeConfig cfg = StackSizeConfig.get();
        assertEquals(128, cfg.items64Limit);
        assertEquals(32, cfg.items16Limit);
        assertEquals(1, cfg.items1Limit);
        assertEquals(16, cfg.stewLimit);
        assertEquals(8, cfg.maxDropEntities);

        cfg.items64Limit = 999;
        cfg.stewLimit = 24;
        StackSizeConfig.save();
        String saved = Files.readString(cfgFile, StandardCharsets.UTF_8);
        assertTrue(saved.contains("999"), "Saved JSON must persist updated items64Limit");
        assertTrue(saved.contains("24"), "Saved JSON must persist updated stewLimit");

        // Partial JSON missing fields should keep sane defaults
        Files.writeString(cfgFile, "{\"items16Limit\": 48}", StandardCharsets.UTF_8);
        StackSizeConfig.load(tempDir);
        assertEquals(48, StackSizeConfig.get().items16Limit);
        assertEquals(16, StackSizeConfig.get().stewLimit);

        // Verify data-driven stew tag resource
        String stewsTag = Files.readString(Paths.get("src/main/resources/data/stack-size-adjuster/tags/item/stews.json"), StandardCharsets.UTF_8);
        assertTrue(stewsTag.contains("minecraft:mushroom_stew"));
        assertTrue(stewsTag.contains("minecraft:rabbit_stew"));
        assertTrue(stewsTag.contains("minecraft:beetroot_soup"));
        assertTrue(stewsTag.contains("minecraft:suspicious_stew"));
        assertTrue(stewsTag.contains("#c:foods/soup"));

        // Verify en_us.json keys
        String lang = Files.readString(Paths.get("src/main/resources/assets/stacksizeadjuster/lang/en_us.json"), StandardCharsets.UTF_8);
        assertTrue(lang.contains("config.stacksizeadjuster.option.limit_stew"));
        assertTrue(lang.contains("gamerule.stack-size-adjuster.stew_limit"));

        // Verify YACL screen binds stewLimit
        String yacl = Files.readString(Paths.get("src/main/java/net/instantgratification/stacksizeadjuster/client/YaclScreenHelper.java"), StandardCharsets.UTF_8);
        assertTrue(yacl.contains("config.stewLimit"));
        assertTrue(yacl.contains("config.stacksizeadjuster.option.limit_stew"));
    }

    @Test
    @DisplayName("Pillar 1: Chaos property fuzzing over 10,000 stewLimit & boundary values")
    void testStewLimitChaosFuzzing() {
        Random rng = new Random(0x57E4L);
        for (int i = 0; i < 10_000; i++) {
            int candidate = switch (i % 5) {
                case 0 -> Integer.MAX_VALUE;
                case 1 -> 1;
                case 2 -> 0;
                case 3 -> -Math.abs(rng.nextInt());
                default -> 1 + rng.nextInt(Integer.MAX_VALUE - 1);
            };
            StackSizeManager.setLimit("stew_limit", candidate, null);
            assertEquals(candidate, StackSizeManager.getStewLimit());
            int safe = StackSizeManager.getModifiedStackSize(null, 1);
            assertTrue(safe > 0, "Modified stack size must always stay positive");
        }
    }

    @Test
    @DisplayName("Pillar 4: Behavioral stew tag precedence, unbound safety & negative parity")
    void testStewTagPrecedenceAndNegativeParity() throws Exception {
        // Unbound tags before datapack load must not throw
        assertEquals(1, StackSizeManager.getModifiedStackSize(Items.MUSHROOM_STEW, 1));

        List<Item> stewItems = List.of(Items.MUSHROOM_STEW, Items.RABBIT_STEW, Items.BEETROOT_SOUP, Items.SUSPICIOUS_STEW);
        List<Set<TagKey<Item>>> prevStewTags = new ArrayList<>();
        for (Item item : stewItems) {
            prevStewTags.add(readBoundTags(item.builtInRegistryHolder()));
        }
        Set<TagKey<Item>> prevAppleTags = readBoundTags(Items.APPLE.builtInRegistryHolder());

        try {
            for (Item item : stewItems) {
                bindTags(item.builtInRegistryHolder(), Set.of(StackSizeManager.STEWS_TAG));
            }
            bindTags(Items.APPLE.builtInRegistryHolder(), Set.of(StackSizeManager.C_STACK_SIZE_EXEMPT));

            StackSizeManager.setLimits(128, 32, 1, 16, null);
            for (Item stew : stewItems) {
                assertEquals(16, StackSizeManager.getModifiedStackSize(stew, 1), "Stew must stack to stew_limit=16 even when items_1_limit=1");
            }

            StackSizeManager.setLimit("stew_limit", 64, null);
            assertEquals(64, StackSizeManager.getModifiedStackSize(Items.MUSHROOM_STEW, 1));
            StackSizeManager.setLimit("stew_limit", Integer.MAX_VALUE, null);
            assertEquals(Integer.MAX_VALUE, StackSizeManager.getModifiedStackSize(Items.RABBIT_STEW, 1));

            // Exempt item keeps original stack size
            assertEquals(64, StackSizeManager.getModifiedStackSize(Items.APPLE, 64));

            // Non-stew unstackables remain governed by items_1_limit = 1
            assertEquals(1, StackSizeManager.getModifiedStackSize(Items.POTION, 1));
            assertEquals(1, StackSizeManager.getModifiedStackSize(Items.DIAMOND_SWORD, 1));
            assertEquals(1, StackSizeManager.getModifiedStackSize(Items.BUCKET, 1));

            // Different Suspicious Stew effects never merge; identical ones match
            if (!Items.SUSPICIOUS_STEW.builtInRegistryHolder().areComponentsBound()) {
                Items.SUSPICIOUS_STEW.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
            }
            ItemStack regenA = new ItemStack(Items.SUSPICIOUS_STEW);
            regenA.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of(
                new SuspiciousStewEffects.Entry(MobEffects.REGENERATION, 100)
            )));
            ItemStack regenB = regenA.copy();
            ItemStack poison = new ItemStack(Items.SUSPICIOUS_STEW);
            poison.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of(
                new SuspiciousStewEffects.Entry(MobEffects.POISON, 100)
            )));
            assertTrue(ItemStack.isSameItemSameComponents(regenA, regenB), "Identical suspicious stews must stack");
            assertFalse(ItemStack.isSameItemSameComponents(regenA, poison), "Different suspicious stew effects must NEVER merge");
        } finally {
            for (int i = 0; i < stewItems.size(); i++) {
                bindTags(stewItems.get(i).builtInRegistryHolder(), prevStewTags.get(i));
            }
            bindTags(Items.APPLE.builtInRegistryHolder(), prevAppleTags);
        }
    }

    @Test
    @DisplayName("Pillar 2: 50 concurrent threads racing stew_limit updates and reads")
    void testConcurrentLimitReads() throws Exception {
        Set<TagKey<Item>> prevTags = readBoundTags(Items.MUSHROOM_STEW.builtInRegistryHolder());
        bindTags(Items.MUSHROOM_STEW.builtInRegistryHolder(), Set.of(StackSizeManager.STEWS_TAG));
        try (ExecutorService pool = Executors.newFixedThreadPool(50)) {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int t = 0; t < 50; t++) {
                final int idx = t;
                tasks.add(() -> {
                    for (int i = 0; i < 200; i++) {
                        if (idx % 2 == 0) {
                            StackSizeManager.setLimits(128 + i, 32, 1, 16 + (i % 32), null);
                        } else {
                            StackSizeManager.setLimit("stew_limit", 16 + (i % 16), null);
                        }
                        int v = StackSizeManager.getModifiedStackSize(Items.MUSHROOM_STEW, 1);
                        int sword = StackSizeManager.getModifiedStackSize(Items.DIAMOND_SWORD, 1);
                        if (v <= 0 || sword <= 0) {
                            return false;
                        }
                    }
                    return true;
                });
            }
            for (Future<Boolean> f : pool.invokeAll(tasks)) {
                assertTrue(f.get());
            }
        } finally {
            bindTags(Items.MUSHROOM_STEW.builtInRegistryHolder(), prevTags);
        }
    }
}
