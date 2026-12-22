package net.instantgratification.stacksizeadjuster;

import net.dasik.social.api.gamerule.DynamicGameRuleManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
import net.instantgratification.stacksizeadjuster.config.StackSizeConfig;
import net.instantgratification.stacksizeadjuster.network.StackSizeLimitSyncPayload;
import net.instantgratification.stacksizeadjuster.util.StackSizeManager;
import net.instantgratification.stacksizeadjuster.util.StackSizeSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StackSizeAdjusterFabric implements ModInitializer {
    public static final String MOD_ID = "stack-size-adjuster";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static GameRuleCategory CUSTOM_CATEGORY;

    public static GameRule<Integer> ITEMS_64_LIMIT;
    public static GameRule<Integer> ITEMS_16_LIMIT;
    public static GameRule<Integer> ITEMS_1_LIMIT;
    public static GameRule<Integer> STEW_LIMIT;
    public static GameRule<Integer> MAX_DROP_ENTITIES;

    public static int maxDropEntities = 8;

    @Override
    public void onInitialize() {
        LOGGER.info("Instant Gratification: Stack Size Adjuster Initialized (1.21.11)");
        if (FabricLoader.getInstance().isModLoaded("stew-stacker-addon")) {
            LOGGER.warn("Detected legacy 'stew-stacker-addon'. Stew and soup stacking is now built into Stack Size Adjuster (stack-size-adjuster:stew_limit); you can safely remove stew-stacker-addon.");
        }
        StackSizeSupport.logSupportNotice();

        // Load config baseline template
        StackSizeConfig.load(FabricLoader.getInstance().getConfigDir());
        maxDropEntities = StackSizeConfig.get().maxDropEntities;

        // Register GameRules with dynamic defaults loaded from baseline config
        CUSTOM_CATEGORY = DynamicGameRuleManager.registerCategory(Identifier.fromNamespaceAndPath(MOD_ID, MOD_ID));

        ITEMS_64_LIMIT = DynamicGameRuleManager.integerRule(MOD_ID + ":items_64_limit", CUSTOM_CATEGORY, StackSizeConfig.get().items64Limit)
            .name("64-Stack Limit")
            .description("Maximum stack size for items that naturally stack to 64.")
            .range(1, Integer.MAX_VALUE)
            .register();

        ITEMS_16_LIMIT = DynamicGameRuleManager.integerRule(MOD_ID + ":items_16_limit", CUSTOM_CATEGORY, StackSizeConfig.get().items16Limit)
            .name("16-Stack Limit")
            .description("Maximum stack size for items that naturally stack to 16.")
            .range(1, Integer.MAX_VALUE)
            .register();

        ITEMS_1_LIMIT = DynamicGameRuleManager.integerRule(MOD_ID + ":items_1_limit", CUSTOM_CATEGORY, StackSizeConfig.get().items1Limit)
            .name("1-Stack Limit")
            .description("Maximum stack size for items that naturally stack to 1.")
            .range(1, Integer.MAX_VALUE)
            .register();

        STEW_LIMIT = DynamicGameRuleManager.integerRule(MOD_ID + ":stew_limit", CUSTOM_CATEGORY, StackSizeConfig.get().stewLimit)
            .name("Stew Limit")
            .description("Maximum stack size for stews and soups (#stack-size-adjuster:stews). Default: 16")
            .range(1, Integer.MAX_VALUE)
            .register();

        MAX_DROP_ENTITIES = DynamicGameRuleManager.integerRule(MOD_ID + ":max_drop_entities", CUSTOM_CATEGORY, StackSizeConfig.get().maxDropEntities)
            .name("Max Drop Entities")
            .description("Maximum item entities spawned per inventory slot when broken.")
            .range(1, 64)
            .register();

        // Change callbacks invoking StackSizeManager.setLimits(...)
        GameRuleEvents.changeCallback(ITEMS_64_LIMIT).register((val, server) -> {
            StackSizeManager.setLimit("items_64_limit", val, server);
            broadcastSync(server);
        });

        GameRuleEvents.changeCallback(ITEMS_16_LIMIT).register((val, server) -> {
            StackSizeManager.setLimit("items_16_limit", val, server);
            broadcastSync(server);
        });

        GameRuleEvents.changeCallback(ITEMS_1_LIMIT).register((val, server) -> {
            StackSizeManager.setLimit("items_1_limit", val, server);
            broadcastSync(server);
        });

        GameRuleEvents.changeCallback(STEW_LIMIT).register((val, server) -> {
            StackSizeManager.setLimit("stew_limit", val, server);
            broadcastSync(server);
        });

        GameRuleEvents.changeCallback(MAX_DROP_ENTITIES).register((val, server) -> {
            maxDropEntities = val;
        });

        // Register payload via PayloadTypeRegistry.playS2C().register(...)
        PayloadTypeRegistry.playS2C().register(StackSizeLimitSyncPayload.TYPE, StackSizeLimitSyncPayload.CODEC);

        // Send sync payload on ServerPlayConnectionEvents.JOIN (vanilla clients omit optional S2C channel)
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler, StackSizeLimitSyncPayload.TYPE)) {
                sender.sendPacket(new StackSizeLimitSyncPayload(
                    StackSizeManager.getLimit64(),
                    StackSizeManager.getLimit16(),
                    StackSizeManager.getLimit1(),
                    StackSizeManager.getStewLimit()
                ));
            }
        });

        // Synchronize on ServerLifecycleEvents.SERVER_STARTED
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            StackSizeConfig.load(FabricLoader.getInstance().getConfigDir());

            GameRules rules = server.overworld().getGameRules();

            if (!server.getWorldData().overworldData().isInitialized()) {
                rules.set(ITEMS_64_LIMIT, StackSizeConfig.get().items64Limit, server);
                rules.set(ITEMS_16_LIMIT, StackSizeConfig.get().items16Limit, server);
                rules.set(ITEMS_1_LIMIT, StackSizeConfig.get().items1Limit, server);
                rules.set(STEW_LIMIT, StackSizeConfig.get().stewLimit, server);
                rules.set(MAX_DROP_ENTITIES, StackSizeConfig.get().maxDropEntities, server);
            }

            int l64 = rules.get(ITEMS_64_LIMIT);
            int l16 = rules.get(ITEMS_16_LIMIT);
            int l1 = rules.get(ITEMS_1_LIMIT);
            int stew = rules.get(STEW_LIMIT);
            maxDropEntities = rules.get(MAX_DROP_ENTITIES);
            StackSizeManager.setLimits(l64, l16, l1, stew, server);
        });
    }

    private static void broadcastSync(MinecraftServer server) {
        if (server == null) return;
        StackSizeLimitSyncPayload payload = new StackSizeLimitSyncPayload(
            StackSizeManager.getLimit64(),
            StackSizeManager.getLimit16(),
            StackSizeManager.getLimit1(),
            StackSizeManager.getStewLimit()
        );
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (ServerPlayNetworking.canSend(player, StackSizeLimitSyncPayload.TYPE)) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
