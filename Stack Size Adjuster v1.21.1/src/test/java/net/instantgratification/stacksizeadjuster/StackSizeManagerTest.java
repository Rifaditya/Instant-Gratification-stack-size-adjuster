package net.instantgratification.stacksizeadjuster;

import net.instantgratification.stacksizeadjuster.config.StackSizeConfig;
import net.instantgratification.stacksizeadjuster.util.CustomStackSizeOverride;
import net.instantgratification.stacksizeadjuster.util.StackSizeManager;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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

public class StackSizeManagerTest {

    @BeforeAll
    public static void setupMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    @AfterEach
    public void resetManagerState() throws Exception {
        StackSizeManager.setClientLimits(64, 16, 1, 16);

        Field customOverridesField = StackSizeManager.class.getDeclaredField("CUSTOM_OVERRIDES");
        customOverridesField.setAccessible(true);
        ((List<?>) customOverridesField.get(null)).clear();

        Field overridesField = StackSizeManager.class.getDeclaredField("OVERRIDES");
        overridesField.setAccessible(true);
        ((List<?>) overridesField.get(null)).clear();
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
    @DisplayName("Verify default stack size limit mapping (64, 16, 1, stew=16)")
    public void testDefaultLimitMapping() {
        assertEquals(64, StackSizeManager.getLimit64());
        assertEquals(16, StackSizeManager.getLimit16());
        assertEquals(1, StackSizeManager.getLimit1());
        assertEquals(16, StackSizeManager.getStewLimit());

        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 64));
        assertEquals(16, StackSizeManager.getModifiedStackSize(null, 16));
        assertEquals(1, StackSizeManager.getModifiedStackSize(null, 1));
        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 100));
        assertEquals(16, StackSizeManager.getModifiedStackSize(null, 32));
    }

    @Test
    @DisplayName("Verify custom limits applied via setLimits and setLimit")
    public void testCustomLimitsViaSetLimits() {
        StackSizeManager.setLimits(128, 32, 8, 24, null);

        assertEquals(128, StackSizeManager.getLimit64());
        assertEquals(32, StackSizeManager.getLimit16());
        assertEquals(8, StackSizeManager.getLimit1());
        assertEquals(24, StackSizeManager.getStewLimit());

        StackSizeManager.setLimit("items_64_limit", 256, null);
        assertEquals(256, StackSizeManager.getLimit64());
        StackSizeManager.setLimit("items_16_limit", 64, null);
        assertEquals(64, StackSizeManager.getLimit16());
        StackSizeManager.setLimit("items_1_limit", 16, null);
        assertEquals(16, StackSizeManager.getLimit1());
        StackSizeManager.setLimit("stew_limit", 48, null);
        assertEquals(48, StackSizeManager.getStewLimit());
    }

    @Test
    @DisplayName("Verify CustomStackSizeOverride precedence over general limits")
    public void testCustomStackSizeOverridePrecedence() {
        StackSizeManager.setLimits(128, 32, 1, 16, null);

        CustomStackSizeOverride testOverride = (item, original) -> (original == 16) ? 99 : -1;
        StackSizeManager.registerOverride(testOverride);

        assertEquals(99, StackSizeManager.getModifiedStackSize(null, 16));
        assertEquals(128, StackSizeManager.getModifiedStackSize(null, 64));

        CustomStackSizeOverride zeroOverride = (item, original) -> (original == 1) ? 0 : -1;
        StackSizeManager.registerOverride(zeroOverride);
        assertEquals(0, StackSizeManager.getModifiedStackSize(null, 1));
    }

    @Test
    @DisplayName("Verify fail-safe guard preventing <= 0 returns for category fallback")
    public void testFailSafeGuardPreventingZeroOrNegative() {
        StackSizeManager.setLimits(0, -5, -100, 0, null);

        assertEquals(64, StackSizeManager.getModifiedStackSize(null, 64));
        assertEquals(16, StackSizeManager.getModifiedStackSize(null, 16));
        assertEquals(1, StackSizeManager.getModifiedStackSize(null, 1));
        assertEquals(0, StackSizeManager.getModifiedStackSize(null, 0));
        assertEquals(-1, StackSizeManager.getModifiedStackSize(null, -1));
    }

    @Test
    @DisplayName("Pillar 1: Chaos property fuzzing over 10,000 stewLimit & boundary values")
    public void testStewLimitChaosFuzzing() {
        Random rng = new Random(0x57E4L);
        for (int i = 0; i < 10_000; i++) {
            int candidate;
            switch (i % 5) {
                case 0 -> candidate = Integer.MAX_VALUE;
                case 1 -> candidate = 1;
                case 2 -> candidate = 0;
                case 3 -> candidate = -Math.abs(rng.nextInt());
                default -> candidate = 1 + rng.nextInt(Integer.MAX_VALUE - 1);
            }
            StackSizeManager.setLimit("stew_limit", candidate, null);
            assertEquals(candidate, StackSizeManager.getStewLimit());
            assertTrue(StackSizeManager.getModifiedStackSize(null, 1) > 0);
        }
    }

    @Test
    @DisplayName("Pillar 3: StackSizeConfig, stews.json tag, and en_us.json sync")
    public void testConfigAndResourceSync(@TempDir Path tempDir) throws Exception {
        StackSizeConfig.load(tempDir);
        assertEquals(16, StackSizeConfig.get().stewLimit);
        StackSizeConfig.get().stewLimit = 24;
        StackSizeConfig.save();

        Files.writeString(tempDir.resolve("stack-size-adjuster.json"), "{\"items16Limit\": 48}", StandardCharsets.UTF_8);
        StackSizeConfig.load(tempDir);
        assertEquals(48, StackSizeConfig.get().items16Limit);

        String stewsTag = Files.readString(Paths.get("src/main/resources/data/stack-size-adjuster/tags/item/stews.json"), StandardCharsets.UTF_8);
        assertTrue(stewsTag.contains("minecraft:mushroom_stew"));
        assertTrue(stewsTag.contains("minecraft:rabbit_stew"));
        assertTrue(stewsTag.contains("minecraft:beetroot_soup"));
        assertTrue(stewsTag.contains("minecraft:suspicious_stew"));
        assertTrue(stewsTag.contains("#c:foods/soup"));

        for (String ns : List.of("stacksizeadjuster", "stack-size-adjuster")) {
            String lang = Files.readString(Paths.get("src/main/resources/assets/" + ns + "/lang/en_us.json"), StandardCharsets.UTF_8);
            assertTrue(lang.contains("config.stacksizeadjuster.option.limit_stew"));
            assertTrue(lang.contains("gamerule.stack-size-adjuster.stew_limit"));
        }
    }

    @Test
    @DisplayName("Pillar 4: Behavioral stew tag precedence, unbound safety & negative parity")
    public void testStewTagPrecedenceAndNegativeParity() throws Exception {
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
                assertEquals(16, StackSizeManager.getModifiedStackSize(stew, 1));
            }
            StackSizeManager.setLimit("stew_limit", Integer.MAX_VALUE, null);
            assertEquals(Integer.MAX_VALUE, StackSizeManager.getModifiedStackSize(Items.MUSHROOM_STEW, 1));

            assertEquals(64, StackSizeManager.getModifiedStackSize(Items.APPLE, 64));
            assertEquals(1, StackSizeManager.getModifiedStackSize(Items.POTION, 1));
            assertEquals(1, StackSizeManager.getModifiedStackSize(Items.DIAMOND_SWORD, 1));
            assertEquals(1, StackSizeManager.getModifiedStackSize(Items.BUCKET, 1));

            ItemStack regenA = new ItemStack(Items.SUSPICIOUS_STEW);
            regenA.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of(
                new SuspiciousStewEffects.Entry(MobEffects.REGENERATION, 100)
            )));
            ItemStack regenB = regenA.copy();
            ItemStack poison = new ItemStack(Items.SUSPICIOUS_STEW);
            poison.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of(
                new SuspiciousStewEffects.Entry(MobEffects.POISON, 100)
            )));
            assertTrue(ItemStack.isSameItemSameComponents(regenA, regenB));
            assertFalse(ItemStack.isSameItemSameComponents(regenA, poison));
        } finally {
            for (int i = 0; i < stewItems.size(); i++) {
                bindTags(stewItems.get(i).builtInRegistryHolder(), prevStewTags.get(i));
            }
            bindTags(Items.APPLE.builtInRegistryHolder(), prevAppleTags);
        }
    }

    @Test
    @DisplayName("Pillar 2: 50 concurrent threads racing stew_limit updates and reads")
    public void testConcurrentLimitReads() throws Exception {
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
                        if (StackSizeManager.getModifiedStackSize(Items.MUSHROOM_STEW, 1) <= 0
                            || StackSizeManager.getModifiedStackSize(Items.DIAMOND_SWORD, 1) <= 0) {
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
