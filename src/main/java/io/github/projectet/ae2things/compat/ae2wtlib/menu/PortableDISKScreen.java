// Based on code from AE2WirelessTerminalLibrary by mari_023 (MIT License)
package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.IconButton;
import de.mari_023.ae2wtlib.api.TextConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class PortableDISKScreen extends MEStorageScreen<PortableDISKMenu> {
    private final IconButton magnetCardMenuButton;

    public PortableDISKScreen(PortableDISKMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        magnetCardMenuButton = new MagnetToolbarButton(btn -> getMenu().openMagnetMenu());
        magnetCardMenuButton.setMessage(TextConstants.MAGNET_FILTER);
        addToLeftToolbar(magnetCardMenuButton);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        magnetCardMenuButton.setVisibility(
            switch (getMenu().getMagnetMode()) {
                case INVALID, NO_CARD -> false;
                case OFF, PICKUP_ME, PICKUP_INVENTORY, PICKUP_ME_NO_MAGNET -> true;
            });
    }
}
