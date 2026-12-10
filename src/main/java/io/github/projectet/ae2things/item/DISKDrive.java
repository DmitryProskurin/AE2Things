package io.github.projectet.ae2things.item;

import appeng.api.config.FuzzyMode;
import appeng.api.ids.AEComponents;
import appeng.api.stacks.AEKeyType;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.hooks.AEToolItem;
import appeng.items.contents.CellConfig;
import appeng.util.ConfigInventory;
import appeng.util.InteractionUtil;
import appeng.util.Platform;
import io.github.projectet.ae2things.definitions.AE2TComponents;
import io.github.projectet.ae2things.definitions.AE2TItems;
import io.github.projectet.ae2things.storage.DiskCellInfo;
import io.github.projectet.ae2things.storage.IDISKCellItem;
import io.github.projectet.ae2things.util.StorageManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import static appeng.api.storage.StorageCells.getCellInventory;

public class DISKDrive extends Item implements IDISKCellItem, AEToolItem {

    private final int bytes;
    private final double idleDrain;
    private final ItemLike coreItem;

    public DISKDrive(ItemLike coreItem, int kilobytes, double idleDrain, Properties props) {
        super(props);
        this.bytes = kilobytes * 1000;
        this.coreItem = coreItem;
        this.idleDrain = idleDrain;
    }

    @Override
    public AEKeyType getKeyType() {
        return AEKeyType.items();
    }

    @Override
    public int getBytes(ItemStack cellItem) {
        return bytes;
    }

    @Override
    public double getIdleDrain() {
        return idleDrain;
    }

    @Override
    public boolean isEditable(ItemStack is) {
        return true;
    }

    @Override
    public ConfigInventory getConfigInventory(ItemStack is) {
        //type number restriction inside
        return CellConfig.create(Set.of(getKeyType()), is);
    }

    @Override
    public FuzzyMode getFuzzyMode(ItemStack is) {
        return is.getOrDefault(AEComponents.STORAGE_CELL_FUZZY_MODE, FuzzyMode.IGNORE_ALL);
    }

    @Override
    public void setFuzzyMode(ItemStack is, FuzzyMode fzMode) {
        is.set(AEComponents.STORAGE_CELL_FUZZY_MODE, fzMode);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            this.disassembleDrive(player.getItemInHand(hand), player);
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public IUpgradeInventory getUpgrades(ItemStack is) {
        return UpgradeInventories.forItem(is, 2);
    }

    private boolean disassembleDrive(final ItemStack stack, final Player player) {
        if (!InteractionUtil.isInAlternateUseMode(player)) {
            return false;
        }

        var playerInventory = player.getInventory();
        if (playerInventory.getSelectedItem() != stack) {
            return false;
        }

        var inv = getCellInventory(stack, null);
        if (inv != null && !inv.getAvailableStacks().isEmpty()) {
            player.sendOverlayMessage(Component.translatable("chat.ae2things.onlyEmptyDisksCanBeDisassembled"));
            return false;
        }

        var info = stack.getOrDefault(AE2TComponents.DISK_CELL_INFO, DiskCellInfo.DEFAULT);
        if (!info.isDefault()) {
            StorageManager.deleteDISK(info.uuidAsUUID(), player.level().getServer());
        }

        playerInventory.setItem(playerInventory.getSelectedSlot(), ItemStack.EMPTY);
        //todo get core from recipe
        playerInventory.placeItemBackInInventory(new ItemStack(coreItem), Prediction.SERVER_ONLY);
        getUpgrades(stack).forEach(s -> playerInventory.placeItemBackInInventory(s, Prediction.SERVER_ONLY));
        playerInventory.placeItemBackInInventory(new ItemStack(AE2TItems.DISK_HOUSING), Prediction.SERVER_ONLY);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack,
                                TooltipContext context,
                                TooltipDisplay tooltipDisplay, Consumer<Component> lines,
                                TooltipFlag tooltipFlags) {
        if (!Platform.isClient()) return;
        lines.accept(Component.translatable("gui.ae2things.disk_abbr").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        addCellInformationToTooltip(stack, lines);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return buildCellTooltipImage(stack, this.getUpgrades(stack));
    }

    @Override
    public void onDestroyed(ItemEntity itemEntity, DamageSource damageSource) {
        super.onDestroyed(itemEntity, damageSource);
        this.deleteFromStorageAtDestroy(itemEntity);
    }
}
