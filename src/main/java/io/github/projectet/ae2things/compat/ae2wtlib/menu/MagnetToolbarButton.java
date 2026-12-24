package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.IconButton;
import de.mari_023.ae2wtlib.api.gui.AE2wtlibIcons;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class MagnetToolbarButton extends IconButton {
    public MagnetToolbarButton(OnPress onPress) {
        super(onPress);
        this.setMessage(Component.translatable("gui.ae2wtlib.magnetcard"));
    }

    @Override
    protected Identifier getIcon() {
        return null;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics) {
        super.extractContents(guiGraphics);

        if (this.visible) {
            int yOffset = isHovered() ? 1 : 0;
            Blitter.guiSprite(AE2wtlibIcons.MAGNET)
                .dest(getX(), getY() + 1 + yOffset)
                .blit(guiGraphics);
        }
    }
}
