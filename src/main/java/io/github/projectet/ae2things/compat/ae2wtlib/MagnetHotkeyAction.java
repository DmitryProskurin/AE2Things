// Based on code from AE2WirelessTerminalLibrary by mari_023 (MIT License)
package io.github.projectet.ae2things.compat.ae2wtlib;

import appeng.api.features.HotkeyAction;
import de.mari_023.ae2wtlib.api.TextConstants;
import de.mari_023.ae2wtlib.wct.magnet_card.MagnetMode;
import net.minecraft.world.entity.player.Player;

public class MagnetHotkeyAction  implements HotkeyAction {
    @Override
    public boolean run(Player player) {
        var portableDiskStack = PortableDISKHandler.get(player).getPortableDisk();
        if (portableDiskStack.isEmpty())
            return false;

        MagnetMode magnetMode = MagnetHandler.getMagnetMode(portableDiskStack);
        magnetMode = switch (magnetMode) {
            case OFF -> {
                player.displayClientMessage(TextConstants.HOTKEY_MAGNETCARD_INVENTORY, true);
                yield MagnetMode.PICKUP_INVENTORY;
            }
            case PICKUP_INVENTORY -> {
                player.displayClientMessage(TextConstants.HOTKEY_MAGNETCARD_ME, true);
                yield MagnetMode.PICKUP_ME;
            }
            case PICKUP_ME -> {
                player.displayClientMessage(TextConstants.PICKUP_ME_NO_MAGNET, true);
                yield MagnetMode.PICKUP_ME_NO_MAGNET;
            }
            case PICKUP_ME_NO_MAGNET -> {
                player.displayClientMessage(TextConstants.HOTKEY_MAGNETCARD_OFF, true);
                yield MagnetMode.OFF;
            }
            default -> magnetMode;
        };
        MagnetHandler.saveMagnetMode(portableDiskStack, magnetMode);
        return true;
    }
}