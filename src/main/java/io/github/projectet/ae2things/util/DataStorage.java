package io.github.projectet.ae2things.util;

import appeng.api.stacks.AEKey;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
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
}
