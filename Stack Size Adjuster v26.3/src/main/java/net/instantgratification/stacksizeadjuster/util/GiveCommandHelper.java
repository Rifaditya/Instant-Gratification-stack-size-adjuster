package net.instantgratification.stacksizeadjuster.util;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

// Verified against: GiveCommand.java (26.3 Release)
public class GiveCommandHelper {
    public static int giveItem(CommandSourceStack source, ItemInput input, Collection<ServerPlayer> players, int count) throws CommandSyntaxException {
        if (count <= 0 || players == null || players.isEmpty()) {
            return 0;
        }

        ItemStack prototypeItemStack = input.createItemStack(1);
        int maxStackSize = prototypeItemStack.getMaxStackSize();
        long maxAllowedCountLong = (long) maxStackSize * 100;

        if (count > maxAllowedCountLong) {
            int displayCount = (int) Math.min(maxAllowedCountLong, Integer.MAX_VALUE);
            source.sendFailure(Component.translatableWithFallback(
                "commands.give.failed.toomanyitems",
                "Cannot give more than %s of %s",
                displayCount,
                prototypeItemStack.getDisplayName()
            ));
            return 0;
        }

        for (ServerPlayer player : players) {
            int remaining = count;
            while (remaining > 0) {
                int size = Math.min(maxStackSize, remaining);
                remaining -= size;
                ItemStack copyToDrop = prototypeItemStack.copyWithCount(size);
                boolean added = player.getInventory().add(copyToDrop);
                if (added && copyToDrop.isEmpty()) {
                    ItemEntity drop = player.createItemStackToDrop(prototypeItemStack.copy(), false, false);
                    if (drop != null) {
                        drop.makeFakeItem();
                        drop.level().addFreshEntity(drop);
                    }
                    player.level().playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.ITEM_PICKUP,
                        SoundSource.PLAYERS,
                        0.2f,
                        ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7f + 1.0f) * 2.0f
                    );
                    player.containerMenu.broadcastChanges();
                } else {
                    ItemEntity drop = player.createItemStackToDrop(copyToDrop, false, false);
                    if (drop != null) {
                        drop.setNoPickUpDelay();
                        drop.setTarget(player.getUUID());
                        drop.level().addFreshEntity(drop);
                    }
                }
            }
        }

        if (players.size() == 1) {
            source.sendSuccess(() -> Component.translatableWithFallback(
                "commands.give.success.single",
                "Gave %s %s to %s",
                count,
                prototypeItemStack.getDisplayName(),
                players.iterator().next().getDisplayName()
            ), true);
        } else {
            source.sendSuccess(() -> Component.translatableWithFallback(
                "commands.give.success.multiple",
                "Gave %s %s to %s players",
                count,
                prototypeItemStack.getDisplayName(),
                players.size()
            ), true);
        }
        return players.size();
    }
}
