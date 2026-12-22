package net.instantgratification.stacksizeadjuster;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pillar 5 Contract Suite for Stack Size Adjuster (MC 1.20.1).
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
                assertFalse(
                    content.contains("Class.forName"),
                    "Forbidden Class.forName in common source: " + normalized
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
    @DisplayName("Pillar 5: Manifest & Server-Side Primacy Contract")
    void testManifestAndServerSidePrimacy() throws Exception {
        String modJson = Files.readString(Paths.get("src/main/resources/fabric.mod.json"), StandardCharsets.UTF_8);
        assertTrue(modJson.contains("\"license\": \"DSRL-1.0\""));
        assertTrue(modJson.contains("\"environment\": \"*\""));
        assertFalse(modJson.contains("stew-stacker-addon"), "Do not add hard breaks for stew-stacker-addon");
        assertTrue(modJson.contains("net.instantgratification.stacksizeadjuster.client.ModMenuIntegration"));

        String fabricMain = Files.readString(Paths.get("src/main/java/net/instantgratification/stacksizeadjuster/StackSizeAdjusterFabric.java"), StandardCharsets.UTF_8);
        assertTrue(fabricMain.contains("ServerPlayNetworking.canSend"), "S2C sync must guard against unmodded vanilla clients");
        assertTrue(fabricMain.contains("stew-stacker-addon"), "Soft deprecation warning for stew-stacker-addon must be present");

        assertNotNull(net.minecraft.world.item.BowlFoodItem.class.getDeclaredMethod(
            "finishUsingItem",
            net.minecraft.world.item.ItemStack.class,
            net.minecraft.world.level.Level.class,
            net.minecraft.world.entity.LivingEntity.class
        ));
        assertNotNull(net.minecraft.world.item.SuspiciousStewItem.class.getDeclaredMethod(
            "finishUsingItem",
            net.minecraft.world.item.ItemStack.class,
            net.minecraft.world.level.Level.class,
            net.minecraft.world.entity.LivingEntity.class
        ));
        assertNotNull(net.minecraft.world.entity.player.Player.class.getDeclaredMethod(
            "drop",
            net.minecraft.world.item.ItemStack.class,
            boolean.class
        ));
    }
}
