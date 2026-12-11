package io.github.projectet.ae2things.util;

import appeng.api.stacks.AEKey;
import com.mojang.serialization.Codec;
import io.github.projectet.ae2things.AE2Things;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.saveddata.SavedData;

public class DataStorage extends SavedData {

    public static final Codec<DataStorage> CODEC = DISKCodecs.DATA_STORAGE_CODEC;

    private long itemsCount;
    private Object2LongMap<AEKey> stackData;

    public long itemsCount(){
        return this.itemsCount;
    }

    public Object2LongMap<AEKey> stackData(){
        return Object2LongMaps.unmodifiable(this.stackData);
    }

    public DataStorage() {
        this.stackData = new Object2LongOpenHashMap<>();
        itemsCount = 0;
    }

    public void update(Object2LongMap<AEKey> stackData, long itemsCount) {
        this.stackData = new Object2LongOpenHashMap<>(stackData);
        this.itemsCount = itemsCount;
        setDirty();
    }

    public DataStorage(Object2LongMap<AEKey> stackData, long itemCount) {
        this.stackData = stackData;
        this.itemsCount = itemCount;
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
        CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), this)
                .resultOrPartial(err -> AE2Things.LOGGER.error("Failed to save DataStorage: {}", err))
                .ifPresent(tag -> {
                    if (tag instanceof CompoundTag encoded) {
                        compoundTag.merge(encoded);
                    }
                });
        return compoundTag;
    }

    public static DataStorage load(CompoundTag tag, HolderLookup.Provider provider) {
        return CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
                .resultOrPartial(err -> AE2Things.LOGGER.error("Failed to load DataStorage: {}", err))
                .orElseGet(DataStorage::new);
    }
}
