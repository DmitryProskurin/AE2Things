package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.util.Icon;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.IconButton;
import appeng.core.AppEng;
import de.mari_023.ae2wtlib.api.AE2wtlibAPI;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class MagnetToolbarButton extends IconButton {

    private static final Blitter MAGNET_ICON =
        Blitter.texture(AE2wtlibAPI.apiId("textures/guis/icons.png"), 128, 128)
            .src(0, 0, 16, 16);

    public MagnetToolbarButton(OnPress onPress) {
        super(onPress);
        this.setMessage(Component.translatable("gui.ae2wtlib.magnetcard"));
    }

    @Override
    protected Icon getIcon() {
        return null;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partial) {
        super.extractContents(guiGraphics, mouseX, mouseY, partial);

        if (this.visible) {
            int yOffset = isHovered() ? 1 : 0;
            MAGNET_ICON.copy()
                    .dest(getX(), getY() + 1 + yOffset)
                    .blit(guiGraphics);
        }
    }
}
