package io.github.projectet.ae2things.datagen.providers;

import io.github.projectet.ae2things.definitions.AE2TBlocks;
import io.github.projectet.ae2things.definitions.AE2TItems;
import io.github.projectet.ae2things.gui.DISKItemTintSource;
import io.github.projectet.ae2things.gui.PortableDISKItemTintSource;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.stream.Stream;

public class AE2TModelsProvider extends ModelProvider {
    public AE2TModelsProvider(PackOutput output, String modId) {
        super(output, modId);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        getStorageDISKS().forEach(itemHolder -> {
            itemModels.itemModelOutput.accept(
                itemHolder.value(),
                ItemModelUtils.tintedModel(
                    ModelLocationUtils.getModelLocation(itemHolder.value()),
                    ItemModelUtils.constantTint(-1),
                    new DISKItemTintSource()// tintIndex 1 (ваш кастомный ItemTintSource)
                )
            );
        });

        getPortableStorageDISKS().forEach(itemHolder -> {
            itemModels.itemModelOutput.accept(
                itemHolder.value(),
                ItemModelUtils.tintedModel(
                    ModelLocationUtils.getModelLocation(itemHolder.value()),
                    ItemModelUtils.constantTint(-1),
                    new PortableDISKItemTintSource()
                )
            );
        });

        commonItems().forEach(itemHolder -> {
            itemModels.declareCustomModelItem(itemHolder.value());
        });
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.concat(Stream.concat(getStorageDISKS(), getPortableStorageDISKS()), commonItems());
    }

    private Stream<? extends Holder<Item>> getStorageDISKS() {
        return Stream.of(
            AE2TItems.DISK_DRIVE_1K.holder(),
            AE2TItems.DISK_DRIVE_4K.holder(),
            AE2TItems.DISK_DRIVE_16K.holder(),
            AE2TItems.DISK_DRIVE_64K.holder(),
            AE2TItems.DISK_DRIVE_256K.holder());
    }

    private Stream<? extends Holder<Item>> getPortableStorageDISKS() {
        return Stream.of(
            AE2TItems.PORTABLE_DISK_1K.holder(),
            AE2TItems.PORTABLE_DISK_4K.holder(),
            AE2TItems.PORTABLE_DISK_16K.holder(),
            AE2TItems.PORTABLE_DISK_64K.holder(),
            AE2TItems.PORTABLE_DISK_256K.holder());
    }

    private Stream<? extends Holder<Item>> commonItems() {
        return Stream.of(
            AE2TItems.DISK_HOUSING.holder(),
            AE2TBlocks.CRYSTAL_GROWTH.item().holder(),
            AE2TBlocks.ADVANCED_INSCRIBER.item().holder());
    }
}
