package io.github.projectet.ae2things.gui;

import com.mojang.serialization.MapCodec;
import io.github.projectet.ae2things.storage.IDISKCellItem;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public record PortableDISKItemTintSource() implements ItemTintSource {
    public static final MapCodec<PortableDISKItemTintSource> MAP_CODEC = MapCodec.unit(new PortableDISKItemTintSource());

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
        return IDISKCellItem.getLedColorByStoredItems(stack);
    }

    @Override
    public MapCodec<? extends ItemTintSource> type() {
        return MAP_CODEC;
    }
}
