// Based on code from AE2WirelessTerminalLibrary by mari_023 (MIT License)
package io.github.projectet.ae2things.compat.ae2wtlib;

import appeng.integration.modules.curios.CuriosIntegration;
import appeng.menu.locator.ItemMenuHostLocator;
import appeng.menu.locator.MenuLocators;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableMagnetHost;
import io.github.projectet.ae2things.item.PortableDISKItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class PortableDISKHandler {

    public final Player player;
    //not for menu, cache only inventory index.
    @Nullable
    private ItemMenuHostLocator locator;
    @Nullable
    private PortableMagnetHost magnetHost;

    public PortableDISKHandler(Player player) {
        this.player = player;
    }

    public static PortableDISKHandler get(Player player) {
        return player.getData(AE2WTLibCompat.PORTABLE_DISK_HANDLER);
    }

    public void invalidateCache() {
        this.locator = null;
        this.magnetHost = null;
    }

    public ItemStack getPortableDisk() {
        getLocator();
        if (locator != null) {
            return locator.locateItem(player);
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    public ItemMenuHostLocator getLocator() {
        if (locator != null && isValidDiskWithMagnet(locator.locateItem(player))) {
            return locator;
        }

        invalidateCache();
        var cap = player.getCapability(CuriosIntegration.ITEM_HANDLER);
        if (cap != null) {
            for (int i = 0; i < cap.size(); i++) {
                var resource = cap.getResource(i);
                if (!isValidDiskWithMagnet(resource.toStack(cap.getAmountAsInt(i))))
                    continue;

                locator = MenuLocators.forCurioSlot(i);
                return locator;
            }
        }

        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isValidDiskWithMagnet(inv.getItem(i))) {
                locator = MenuLocators.forInventorySlot(i);
                return locator;
            }
        }

        return null;
    }

    @Nullable
    public PortableMagnetHost getMagnetHost() {
        if (getLocator() == null) {
            return null;
        }
        if (magnetHost == null) {
            magnetHost = new PortableMagnetHost(player, this::getPortableDisk);
        }
        return magnetHost;
    }

    private boolean isValidDiskWithMagnet(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof PortableDISKItem;
    }
}
