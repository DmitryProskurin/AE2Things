package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.client.gui.Icon;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.IconButton;
import appeng.core.AppEng;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class MagnetToolbarButton extends IconButton {

    private static final Blitter MAGNET_ICON =
        Blitter.texture(AppEng.makeId("textures/wtlib/guis/icons.png"), 128, 128)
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
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partial) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partial);

        if (this.visible) {
            int yOffset = isHovered() ? 1 : 0;
            MAGNET_ICON.copy()
                    .dest(getX(), getY() + 1 + yOffset)
                    .zOffset(3)
                    .blit(guiGraphics);
        }
    }
}
