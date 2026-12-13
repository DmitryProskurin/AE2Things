// Based on code from AE2WirelessTerminalLibrary by mari_023 (MIT License)
package io.github.projectet.ae2things.compat.ae2wtlib;

import appeng.api.config.IncludeExclude;
import appeng.api.stacks.AEItemKey;
import appeng.api.upgrades.IUpgradeableItem;
import de.mari_023.ae2wtlib.AE2wtlibAdditionalComponents;
import de.mari_023.ae2wtlib.AE2wtlibConfig;
import de.mari_023.ae2wtlib.AE2wtlibItems;
import de.mari_023.ae2wtlib.wct.magnet_card.MagnetMode;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableMagnetHost;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.WeakHashMap;

public class MagnetHandler {
    private static final WeakHashMap<ServerPlayer, Integer> players = new WeakHashMap<>();

    public static void handle(ServerPlayer player, ItemStack terminal) {
        if (players.containsKey(player) && players.get(player) == getTick(player))
            return;
        handleMagnet(player, terminal);
        players.put(player, getTick(player));
    }

    private static int getTick(ServerPlayer player) {
        if (player.getServer() == null)
            return -1;
        return player.getServer().getTickCount();
    }

    private static void handleMagnet(Player player, ItemStack terminal) {
        if (player.isSpectator())
            return;
        if (player.isShiftKeyDown())
            return;
        if (!getMagnetMode(terminal).magnet())
            return;

        var magnetHost = new PortableMagnetHost(player, () -> terminal);

        // if the filter is empty, it will match anything, even in whitelist mode
        if (magnetHost.getPickupFilter().isEmpty() && magnetHost.getPickupMode() == IncludeExclude.WHITELIST)
            return;

        List<ItemEntity> entityItems = player.level().getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(AE2wtlibConfig.CONFIG.magnetCardRange()),
                EntitySelector.ENTITY_STILL_ALIVE);

        for (ItemEntity entityItemNearby : entityItems) {
            var item = AEItemKey.of(entityItemNearby.getItem());
            if (item == null)
                continue;
            if (magnetHost.getPickupFilter().matchesFilter(item,
                    magnetHost.getPickupMode())
                    && !entityItemNearby.getPersistentData().contains("PreventRemoteMovement"))
                entityItemNearby.playerTouch(player);
        }
    }

    public static void saveMagnetMode(ItemStack terminal, MagnetMode magnetSettings) {
        if (magnetSettings == MagnetMode.INVALID || magnetSettings == MagnetMode.NO_CARD)
            return;
        if (!(terminal.getItem() instanceof IUpgradeableItem upgradeableItem))
            return;
        if (!upgradeableItem.getUpgrades(terminal).isInstalled(AE2wtlibItems.MAGNET_CARD))
            return;
        terminal.set(AE2wtlibAdditionalComponents.MAGNET_SETTINGS, magnetSettings);
    }

    public static MagnetMode getMagnetMode(ItemStack terminal) {
        if (!(terminal.getItem() instanceof IUpgradeableItem upgradeableItem))
            return MagnetMode.INVALID;
        if (!upgradeableItem.getUpgrades(terminal).isInstalled(AE2wtlibItems.MAGNET_CARD))
            return MagnetMode.NO_CARD;
        return terminal.getOrDefault(AE2wtlibAdditionalComponents.MAGNET_SETTINGS, MagnetMode.OFF);
    }
}
