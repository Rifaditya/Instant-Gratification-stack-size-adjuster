package net.instantgratification.stacksizeadjuster.test;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pillar 5 Contract Suite for Stack Size Adjuster (MC 26.3).
 */
public class StackSizeAdjusterSidednessContractTest {

    @Test
    @DisplayName("Pillar 5: Common Sources & Bytecode Contain Zero Unguarded Client References")
    void testCommonSourceAndBytecodeSidednessIsolation() throws IOException {
        Path srcRoot = Paths.get("src/main/java");
        assertTrue(Files.exists(srcRoot), "src/main/java directory must exist");

        try (Stream<Path> stream = Files.walk(srcRoot)) {
            List<Path> javaFiles = stream.filter(p -> p.toString().endsWith(".java")).toList();
            assertFalse(javaFiles.isEmpty(), "Java source files must exist");

            for (Path file : javaFiles) {
                String normalized = file.toString().replace('\\', '/');
                if (normalized.contains("/client/") || normalized.endsWith("Client.java")) {
                    continue;
                }

                String content = Files.readString(file, StandardCharsets.UTF_8);
                assertFalse(
                    content.contains("net.minecraft.client."),
                    "Forbidden client package reference in common source: " + normalized
                );
                assertFalse(
                    content.contains("com.mojang.blaze3d."),
                    "Forbidden Blaze3D reference in common source: " + normalized
                );
            }
        }

        Path classesRoot = Paths.get("build/classes/java/main");
        if (Files.exists(classesRoot)) {
            try (Stream<Path> stream = Files.walk(classesRoot)) {
                List<Path> classFiles = stream.filter(p -> p.toString().endsWith(".class")).toList();
                assertFalse(classFiles.isEmpty(), "Compiled classes must exist");
                for (Path classFile : classFiles) {
                    String normalized = classFile.toString().replace('\\', '/');
                    if (normalized.contains("/client/") || normalized.endsWith("Client.class")) {
                        continue;
                    }
                    String rawBytes = new String(Files.readAllBytes(classFile), StandardCharsets.ISO_8859_1);
                    assertFalse(
                        rawBytes.contains("net/minecraft/client/"),
                        "Forbidden net/minecraft/client/ reference in common bytecode: " + normalized
                    );
                    assertFalse(
                        rawBytes.contains("com/mojang/blaze3d/"),
                        "Forbidden com/mojang/blaze3d/ reference in common bytecode: " + normalized
                    );
                }
            }
        }
    }

    @Test
    @DisplayName("Pillar 5: Headerless Java Sources (Zero Stale Per-File Copyright Headers)")
    void testHeaderlessJavaSources() throws IOException {
        for (Path root : List.of(Paths.get("src/main/java"), Paths.get("src/test/java"))) {
            assertTrue(Files.exists(root), "Source root must exist: " + root);
            try (Stream<Path> stream = Files.walk(root)) {
                List<Path> javaFiles = stream.filter(p -> p.toString().endsWith(".java")).toList();
                assertFalse(javaFiles.isEmpty(), "Java files must exist in: " + root);
                for (Path file : javaFiles) {
                    List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
                    assertFalse(lines.isEmpty(), "Java source file must not be empty: " + file);
                    String firstLine = lines.get(0).trim();
                    assertFalse(
                        firstLine.startsWith("// Copyright") || firstLine.contains("GNU GPLv3"),
                        "Stale per-file copyright header on line 1 in: " + file
                    );
                }
            }
        }
    }

    @Test
    @DisplayName("Pillar 5: Zero Legacy Version Guard and Zero Class.forName in Entrypoint")
    void testZeroLegacyVersionGuard() throws IOException {
        String legacyGuard = "ModVersion" + "Guard";
        Path guardPath = Paths.get("src/main/java/net/instantgratification/stacksizeadjuster/util/" + legacyGuard + ".java");
        assertFalse(Files.exists(guardPath), "Obsolete legacy guard class must not exist");

        Path entrypointPath = Paths.get("src/main/java/net/instantgratification/stacksizeadjuster/StackSizeAdjusterFabric.java");
        String entrypointContent = Files.readString(entrypointPath, StandardCharsets.UTF_8);
        assertFalse(entrypointContent.contains(legacyGuard), "Entrypoint must not reference legacy version guard");
        assertFalse(entrypointContent.contains("Class.forName"), "Entrypoint must not invoke Class.forName");
    }

    @Test
    @DisplayName("Pillar 5: GiveCommandHelper 26.3 Drop Bytecode & Classpath Linkage Contract (BL-SZA-009)")
    void testGiveCommandHelperBytecodeAndDropLinkage() throws Exception {
        // Verify the 26.3 LivingEntity/ServerPlayer drop factory exists on live runtime classpath
        Method createDrop = ServerPlayer.class.getMethod("createItemStackToDrop", ItemStack.class, boolean.class, boolean.class);
        assertNotNull(createDrop);

        // Verify GiveCommandHelper.class does not emit deleted 2-arg ServerPlayer.drop(ItemStack, boolean)
        Path helperClass = Paths.get("build/classes/java/main/net/instantgratification/stacksizeadjuster/util/GiveCommandHelper.class");
        assertTrue(Files.exists(helperClass), "GiveCommandHelper.class must exist at: " + helperClass);

        List<String> invalidDrops = new ArrayList<>();
        List<String> seenCreateDrops = new ArrayList<>();
        ClassReader reader = new ClassReader(Files.readAllBytes(helperClass));
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String mName, String mDesc, boolean isInterface) {
                        if ("drop".equals(mName) && "(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;".equals(mDesc)) {
                            invalidDrops.add(owner + "." + mName + mDesc);
                        }
                        if ("createItemStackToDrop".equals(mName)) {
                            seenCreateDrops.add(owner + "." + mName + mDesc);
                        }
                    }
                };
            }
        }, 0);

        assertTrue(invalidDrops.isEmpty(), "Forbidden removed 26.2 ServerPlayer.drop(ItemStack, boolean) calls: " + invalidDrops);
        assertEquals(2, seenCreateDrops.size(), "Expected 2 createItemStackToDrop calls in GiveCommandHelper (pickup + overflow)");
    }

    @Test
    @DisplayName("Pillar 5: Mixin Targets Resolve on Live MC 26.3 Classpath & Manifest Contract")
    void testMixinTargetsAndManifestContract() throws Exception {
        Method giveItem = GiveCommand.class.getDeclaredMethod(
            "giveItem",
            CommandSourceStack.class,
            ItemInput.class,
            Collection.class,
            int.class
        );
        assertNotNull(giveItem);

        Method onRuleChanged = MinecraftServer.class.getDeclaredMethod("onGameRuleChanged", GameRule.class, Object.class);
        assertNotNull(onRuleChanged);

        Method dropItemStack = Containers.class.getDeclaredMethod("dropItemStack", Level.class, double.class, double.class, double.class, ItemStack.class);
        assertNotNull(dropItemStack);

        Method quickCraft = AbstractContainerMenu.class.getDeclaredMethod("getQuickCraftPlaceCount", int.class, int.class, ItemStack.class);
        assertNotNull(quickCraft);

        assertNotNull(Container.class.getDeclaredMethod("getMaxStackSize"));
        assertNotNull(Item.class.getDeclaredMethod("getDefaultMaxStackSize"));
        assertNotNull(ItemInstance.class.getDeclaredMethod("getMaxStackSize"));

        String modJson = Files.readString(Paths.get("src/main/resources/fabric.mod.json"), StandardCharsets.UTF_8);
        assertTrue(modJson.contains("\"id\": \"stack-size-adjuster\""));
        assertTrue(modJson.contains("\"license\": \"DSRL-1.0\""));
        assertTrue(modJson.contains("\"environment\": \"*\""));
        assertFalse(modJson.contains("stew-stacker-addon"), "Do not add hard breaks for stew-stacker-addon");
        assertTrue(modJson.contains("net.instantgratification.stacksizeadjuster.client.ModMenuIntegration"));

        // Verify optional S2C packet sends are guarded with ServerPlayNetworking.canSend for vanilla clients
        String fabricMain = Files.readString(Paths.get("src/main/java/net/instantgratification/stacksizeadjuster/StackSizeAdjusterFabric.java"), StandardCharsets.UTF_8);
        String manager = Files.readString(Paths.get("src/main/java/net/instantgratification/stacksizeadjuster/util/StackSizeManager.java"), StandardCharsets.UTF_8);
        assertTrue(fabricMain.contains("ServerPlayNetworking.canSend"), "Join sync must guard against unmodded vanilla clients");
        assertTrue(fabricMain.contains("stew-stacker-addon"), "Soft deprecation warning for stew-stacker-addon must be present");
        assertTrue(manager.contains("ServerPlayNetworking.canSend"), "Limit broadcast must guard against unmodded vanilla clients");
    }
}
