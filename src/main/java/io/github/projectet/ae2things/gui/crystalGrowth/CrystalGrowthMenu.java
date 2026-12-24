package io.github.projectet.ae2things.gui.crystalGrowth;

import appeng.api.inventories.InternalInventory;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import io.github.projectet.ae2things.AE2Things;
import io.github.projectet.ae2things.block.entity.BECrystalGrowth;
import io.github.projectet.ae2things.inventory.CrystalGrowthSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.stream.IntStream;

public class CrystalGrowthMenu extends UpgradeableMenu<BECrystalGrowth> {

    public static Identifier ID = AE2Things.id("crystal_growth");

    public static MenuType<CrystalGrowthMenu> CRYSTAL_GROWTH_SHT =
            MenuTypeBuilder.create(CrystalGrowthMenu::new, BECrystalGrowth.class)
                    .buildUnregistered(ID);

    private final InternalInventory inventory;
    private final Level world;

    @GuiSync(2)
    public int topRowProg = 0;
    @GuiSync(3)
    public int midRowProg = 0;
    @GuiSync(4)
    public int botRowProg = 0;

    public final IProgressProvider topRow = new IProgressProvider() {
        @Override
        public int getCurrentProgress() {
            return topRowProg;
        }

        @Override
        public int getMaxProgress() {
            return 100;
        }
    };
    public final IProgressProvider midRow = new IProgressProvider() {
        @Override
        public int getCurrentProgress() {
            return midRowProg;
        }

        @Override
        public int getMaxProgress() {
            return 100;
        }
    };
    public final IProgressProvider botRow = new IProgressProvider() {
        @Override
        public int getCurrentProgress() {
            return botRowProg;
        }

        @Override
        public int getMaxProgress() {
            return 100;
        }
    };

    public CrystalGrowthMenu(int id, Inventory ip, BECrystalGrowth crystalGrowth) {
        super(CRYSTAL_GROWTH_SHT, id, ip, crystalGrowth);
        world = ip.player.level();
        inventory = crystalGrowth.getInternalInventory();
        int i = 0;
        for(int y = 0; y < 3; y++) {
            for(int x = 0; x < 4; x++) {
                int xx = 26 + (x * 36);
                int yy = 17 + (y * 18);
                var slotSemantic = x == 3 ? SlotSemantics.MACHINE_OUTPUT : SlotSemantics.MACHINE_INPUT;
                var section = x == 3 ? Slot.Section.INPUT : Slot.Section.RESULT;
                CrystalGrowthSlot slot = new CrystalGrowthSlot(inventory, i, xx, yy, x, world, section);
                this.addSlot(slot, slotSemantic);
                i++;
            }
        }
    }

    @Override
    protected void standardDetectAndSendChanges() {
        if(isServerSide()) {
            topRowProg = getHost().getTopProg();
            midRowProg = getHost().getMidProg();
            botRowProg = getHost().getBotProg();
        }
        super.standardDetectAndSendChanges();
    }

    @Override
    public boolean stillValid(Player PlayerEntity) {
        return true;
    }
}
