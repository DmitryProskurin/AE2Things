package io.github.projectet.ae2things.compat.ae2wtlib;

import appeng.api.config.Actionable;
import appeng.api.config.IncludeExclude;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.StorageCells;
import appeng.api.storage.StorageHelper;
import appeng.api.storage.cells.StorageCell;
import appeng.api.upgrades.Upgrades;
import appeng.hotkeys.HotkeyActions;
import appeng.me.helpers.PlayerSource;
import de.mari_023.ae2wtlib.AE2wtlibItems;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableMagnetHost;
import io.github.projectet.ae2things.definitions.AE2TItems;
import io.github.projectet.ae2things.item.PortableDISKEnergySource;
import io.github.projectet.ae2things.item.PortableDISKItem;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

public class AE2WTLibCompat {

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AE2WTLibCompat::handleItemPickUp);
        //same key as ae2wtlib
        HotkeyActions.register(new MagnetHotkeyAction(), "ae2wtlib_magnet");
        PortableDISKItem.setMagnetTicker(MagnetHandler::handle);
    }

    public static void addUpgrades() {
        Upgrades.add(AE2wtlibItems.MAGNET_CARD, AE2TItems.PORTABLE_DISK_1K.get(), 1);
        Upgrades.add(AE2wtlibItems.MAGNET_CARD, AE2TItems.PORTABLE_DISK_4K.get(), 1);
        Upgrades.add(AE2wtlibItems.MAGNET_CARD, AE2TItems.PORTABLE_DISK_16K.get(), 1);
        Upgrades.add(AE2wtlibItems.MAGNET_CARD, AE2TItems.PORTABLE_DISK_64K.get(), 1);
        Upgrades.add(AE2wtlibItems.MAGNET_CARD, AE2TItems.PORTABLE_DISK_256K.get(), 1);
    }

    public static ItemStack findActivePortableDisk(Player player) {
        for(var itemStack : player.getInventory().items) {
            if (itemStack.getItem() instanceof PortableDISKItem diskItem){
                return itemStack;
            }
        }
        for (var itemStack : player.getInventory().offhand) {
            if (itemStack.getItem() instanceof PortableDISKItem diskItem) {
                return itemStack;
            }
        }
        return null;
    }

    public static void handleItemPickUp(ItemEntityPickupEvent.Pre event) {
        if (event.canPickup().isFalse())
            return;
        var entity = event.getItemEntity();
        var player = event.getPlayer();
        if (event.canPickup().isDefault()) {
            if (entity.hasPickUpDelay())
                return;
            if (entity.getTarget() != null && !entity.getTarget().equals(player.getUUID()))
                return;
        }

        insertStackInME(entity, player);
    }

    private static void insertStackInME(ItemEntity entity, Player player) {
        ItemStack stack = entity.getItem();
        if (stack.isEmpty())
            return;
        if (player.level().isClientSide())
            return;

        if (!canInsert(stack, player))
            return;

        var portableDiskStack = findActivePortableDisk(player);
        if (portableDiskStack.isEmpty())
            return;

        StorageCell cellInventory = StorageCells.getCellInventory(portableDiskStack, null);
        if (cellInventory == null) {
            return;
        }

        var energySource = new PortableDISKEnergySource(portableDiskStack, (PortableDISKItem) portableDiskStack.getItem());

        AEItemKey key = AEItemKey.of(stack);
        if (key == null) {
            return;
        }

        long inserted = StorageHelper.poweredInsert(
                energySource,
                cellInventory,
                key,
                stack.getCount(),
                new PlayerSource(player),
                Actionable.MODULATE
        );

        if (inserted > 0) {
            int leftover = (int) (stack.getCount() - inserted);
            player.awardStat(Stats.ITEM_PICKED_UP.get(stack.getItem()), (int) inserted);
            player.onItemPickup(entity);
            stack.setCount(leftover);
        }
    }

    private static boolean canInsert(ItemStack stack, Player player) {
        var portableDisk = findActivePortableDisk(player);
        if (portableDisk.isEmpty())
            return false;

        if (player.isShiftKeyDown())
            return false;

        if (!(MagnetHandler.getMagnetMode(portableDisk).pickupToME()))
            return false;

        var magnetHost = new PortableMagnetHost(player, ()-> portableDisk);

        // if the filter is empty, it will match anything, even in whitelist mode
        if (magnetHost.getInsertFilter().isEmpty() && magnetHost.getInsertMode() == IncludeExclude.WHITELIST)
            return false;
        if (!magnetHost.getInsertFilter().matchesFilter(AEItemKey.of(stack), magnetHost.getInsertMode()))
            return false;

        return true;
    }
}
