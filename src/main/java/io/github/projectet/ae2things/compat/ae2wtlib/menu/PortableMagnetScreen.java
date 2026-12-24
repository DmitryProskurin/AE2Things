// Based on code from AE2WirelessTerminalLibrary by mari_023 (MIT License)
package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.api.config.IncludeExclude;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.implementations.AESubScreen;
import appeng.client.gui.style.ScreenStyle;
import de.mari_023.ae2wtlib.api.TextConstants;
import de.mari_023.ae2wtlib.api.gui.AE2wtlibIcons;
import de.mari_023.ae2wtlib.api.gui.IconButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class PortableMagnetScreen  extends AEBaseScreen<PortableMagnetMenu> {
    public PortableMagnetScreen(PortableMagnetMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        AESubScreen.addBackButton(menu, "back", widgets);
        if (menu.getMagnetHost() == null)
            return;

        widgets.add("pickup_mode", new IconButton(b -> menu.togglePickupMode(), AE2wtlibIcons.YES) {
            @Override
            protected Identifier getIcon() {
                return icon(menu.getMagnetHost().getPickupMode());
            }

            @Override
            public Component getMessage() {
                return TextConstants.getPickupMode(menu.getMagnetHost().getPickupMode());
            }
        });

        widgets.add("insert_mode", new IconButton(b -> menu.toggleInsertMode(), AE2wtlibIcons.YES) {
            @Override
            protected Identifier getIcon() {
                return icon(menu.getMagnetHost().getInsertMode());
            }

            @Override
            public Component getMessage() {
                return TextConstants.getInsertMode(menu.getMagnetHost().getInsertMode());
            }
        });

        widgets.add("copy_up", new IconButton(b -> menu.copyUp(), AE2wtlibIcons.UP).withTooltip(TextConstants.COPY_PICKUP));

        widgets.add("copy_down",
                new IconButton(b -> menu.copyDown(), AE2wtlibIcons.DOWN).withTooltip(TextConstants.COPY_INSERT));

        widgets.add("switch",
                new IconButton(b -> menu.switchInsertPickup(), AE2wtlibIcons.SWITCH).withTooltip(TextConstants.SWITCH));
    }

    private Identifier icon(IncludeExclude includeExclude) {
        return switch (includeExclude) {
            case WHITELIST -> AE2wtlibIcons.YES;
            case BLACKLIST -> AE2wtlibIcons.NO;
        };
    }

    // Added to remove the VerticalButtonBar for this Screen - Rid
    @Override
    protected boolean shouldAddToolbar() {
        return false;
    }
}