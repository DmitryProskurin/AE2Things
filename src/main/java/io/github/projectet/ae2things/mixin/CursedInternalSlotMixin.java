package io.github.projectet.ae2things.mixin;

import io.github.projectet.ae2things.storage.DiskCellInfo;
import io.github.projectet.ae2things.definitions.AE2TComponents;
import io.github.projectet.ae2things.util.StorageManager;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.UUID;

@Mixin(AbstractContainerMenu.class)
public abstract class CursedInternalSlotMixin {

    @Final
    @Shadow
    public NonNullList<Slot> slots;

    @Inject(
            method = "doClick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;copyWithCount(I)Lnet/minecraft/world/item/ItemStack;"
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/inventory/Slot;hasItem()Z"
                    )
            ),
            locals = LocalCapture.CAPTURE_FAILHARD,
            cancellable = true
    )
    public void CLONE(int slotIndex, int button, ClickType actionType, Player player, CallbackInfo ci) {
        if (slotIndex < 0 || slotIndex >= this.slots.size()) {
            return;
        }
        Slot i = this.slots.get(slotIndex);
        var stack = i.getItem();
        if (stack.isEmpty()) return;
        var itemCellInfo = i.getItem().getOrDefault(AE2TComponents.DISK_CELL_INFO, DiskCellInfo.DEFAULT);
        if(!itemCellInfo.isDefault()) {
            var oldStorage = StorageManager.getOrMigrateDisk(itemCellInfo.uuidAsUUID());
            ItemStack newStack = new ItemStack(stack.getItem());
            UUID id = UUID.randomUUID();
            newStack.set(AE2TComponents.DISK_CELL_INFO, new DiskCellInfo(id.toString(), oldStorage.itemsCount()));

            var newStorage = StorageManager.getOrMigrateDisk(id);
            newStorage.update(oldStorage.stackData(), oldStorage.itemsCount());

            newStack.setCount(newStack.getMaxStackSize());
            this.setCarried(newStack);
            ci.cancel();
        }
    }

    @Shadow
    public abstract void setCarried(ItemStack slot);
}
