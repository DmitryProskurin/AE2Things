package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.menu.MenuOpener;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.me.common.MEStorageMenu;
import de.mari_023.ae2wtlib.wct.magnet_card.MagnetHandler;
import de.mari_023.ae2wtlib.wct.magnet_card.MagnetMode;
import io.github.projectet.ae2things.AE2Things;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class PortableDISKMenu extends MEStorageMenu {
    public static final ClientActionKey<Void> MAGNET_MENU = new ClientActionKey<>("magnetMenu");
    private final PortableDISKMenuHost portableDISKMenuHost;

    public static final Identifier ID = AE2Things.id("portable_disk_menu");

    public static final MenuType<PortableDISKMenu> PORTABLE_DISK_MENU_TYPE = MenuTypeBuilder.create(PortableDISKMenu::new, PortableDISKMenuHost.class)
            .buildUnregistered(PortableDISKMenu.ID);

    public PortableDISKMenu(MenuType<?> menuType, int id, Inventory ip, PortableDISKMenuHost host) {
        super(PORTABLE_DISK_MENU_TYPE, id, ip, host);
        this.portableDISKMenuHost = host;
        registerClientAction(MAGNET_MENU, this::openMagnetMenu);
    }

    public void openMagnetMenu() {
        if (isClientSide()) {
            sendClientAction(MAGNET_MENU);
            return;
        }
        MenuOpener.open(PortableMagnetMenu.PORTABLE_MAGNET_MENU_TYPE, getPlayer(), getLocator());
    }

    public MagnetMode getMagnetMode() {
        return MagnetHandler.getMagnetMode(portableDISKMenuHost.getItemStack());
    }
}
