package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.items.contents.PortableCellMenuHost;
import appeng.menu.ISubMenu;
import appeng.menu.locator.ItemMenuHostLocator;
import io.github.projectet.ae2things.item.PortableDISKItem;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;

public class PortableDISKMenuHost extends PortableCellMenuHost<PortableDISKItem> {
    private final PortableMagnetHost magnetHost;

    public PortableDISKMenuHost(PortableDISKItem item, Player player, ItemMenuHostLocator locator, BiConsumer<Player, ISubMenu> returnMainMenu) {
        super(item, player, locator, returnMainMenu);
        this.magnetHost = new PortableMagnetHost(player, this::getItemStack);
    }

    public PortableMagnetHost getMagnetHost() {
        return magnetHost;
    }
}
