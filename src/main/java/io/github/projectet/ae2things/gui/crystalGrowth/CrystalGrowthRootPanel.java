package io.github.projectet.ae2things.gui.crystalGrowth;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.GuiSprites;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.core.AppEng;
import io.github.projectet.ae2things.AE2Things;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CrystalGrowthRootPanel extends UpgradeableScreen<CrystalGrowthMenu> {

    private final ProgressBar pb1;
    private final ProgressBar pb2;
    private final ProgressBar pb3;

    public CrystalGrowthRootPanel(CrystalGrowthMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        this.pb1 = new ProgressBar(this.menu.topRow, ProgressBar.Direction.VERTICAL);
        this.pb2 = new ProgressBar(this.menu.midRow, ProgressBar.Direction.VERTICAL);
        this.pb3 = new ProgressBar(this.menu.botRow, ProgressBar.Direction.VERTICAL);
        widgets.add("pb1", this.pb1);
        widgets.add("pb2", this.pb2);
        widgets.add("pb3", this.pb3);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        this.pb1.setFullMsg(Component.literal((this.menu.topRow.getCurrentProgress() * 100 / this.menu.topRow.getMaxProgress()) + "%"));
        this.pb2.setFullMsg(Component.literal((this.menu.midRow.getCurrentProgress() * 100 / this.menu.midRow.getMaxProgress()) + "%"));
        this.pb3.setFullMsg(Component.literal((this.menu.botRow.getCurrentProgress() * 100 / this.menu.botRow.getMaxProgress()) + "%"));
    }

    @Override
    public void drawBG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(guiGraphics, offsetX, offsetY, mouseX, mouseY, partialTicks);

        var slotBorder = AppEng.makeId("slot_border");
        var slotBg = AppEng.makeId("slot");

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 4; x++) {
                int xx = offsetX + 26 + (x * 36);
                int yy = offsetY + 17 + (y * 18);

                GuiSprites.blit(guiGraphics, slotBorder, xx - 1, yy - 1, 18, 18, -1);
                GuiSprites.blit(guiGraphics, slotBg, xx, yy, 16, 16, -1);
            }
        }

        var progressBarTrack = AppEng.makeId("progress_bar_track");
        for (int y = 0; y < 3; y++) {
            int barX = offsetX + 152;
            int barY = offsetY + 16 + (y * 18);
            GuiSprites.blit(guiGraphics, progressBarTrack, barX, barY, 6, 18, -1);
        }

        var rightArrow = AE2Things.id("right_arrow");
        GuiSprites.blit(guiGraphics, rightArrow, offsetX + 47, offsetY + 40, 10, 8, -1);
        GuiSprites.blit(guiGraphics, rightArrow, offsetX + 83, offsetY + 40, 10, 8, -1);
    }
}
