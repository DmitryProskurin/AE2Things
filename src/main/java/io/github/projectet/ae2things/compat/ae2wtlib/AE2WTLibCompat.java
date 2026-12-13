// Based on code from AE2WirelessTerminalLibrary by mari_023 (MIT License)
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
import io.github.projectet.ae2things.AE2Things;
import io.github.projectet.ae2things.definitions.AE2TItems;
import io.github.projectet.ae2things.item.PortableDISKEnergySource;
import io.github.projectet.ae2things.item.PortableDISKItem;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class AE2WTLibCompat {

    public static final DeferredRegister<AttachmentType<?>> DR =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AE2Things.MOD_ID);

    public static final Supplier<AttachmentType<PortableDISKHandler>> PORTABLE_DISK_HANDLER =
        DR.register(
            "portable_disk_handler",
            () -> AttachmentType.builder(holder -> new PortableDISKHandler((Player) holder)).build()
        );

    public static void init(IEventBus modEventBus) {
        DR.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AE2WTLibCompat::handleItemPickUp);
        //same key as ae2wtlib
        HotkeyActions.register(new MagnetHotkeyAction(), "ae2wtlib_magnet");
        PortableDISKItem.setMagnetTicker(MagnetHandler::handle);
    }

    public static void addUpgrades() {
        for(var itemDefinition : AE2TItems.getPortableStorageItems()) {
            Upgrades.add(AE2wtlibItems.MAGNET_CARD, itemDefinition.get(), 1);
        }
    }

    private static void handleItemPickUp(ItemEntityPickupEvent.Pre event) {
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

        var portableDiskStack = PortableDISKHandler.get(player).getPortableDisk();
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
        var portableDiskHandler = PortableDISKHandler.get(player);
        var portableDisk = portableDiskHandler.getPortableDisk();
        if (portableDisk.isEmpty())
            return false;

        if (player.isShiftKeyDown())
            return false;

        if (!(MagnetHandler.getMagnetMode(portableDisk).pickupToME()))
            return false;

        var magnetHost = portableDiskHandler.getMagnetHost();
        if (magnetHost == null)
            return false;

        // if the filter is empty, it will match anything, even in whitelist mode
        if (magnetHost.getInsertFilter().isEmpty() && magnetHost.getInsertMode() == IncludeExclude.WHITELIST)
            return false;
        if (!magnetHost.getInsertFilter().matchesFilter(AEItemKey.of(stack), magnetHost.getInsertMode()))
            return false;

        return true;
    }
}
