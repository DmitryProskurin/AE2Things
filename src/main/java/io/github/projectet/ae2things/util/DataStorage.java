package io.github.projectet.ae2things.util;

import appeng.api.stacks.AEKey;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;

public class DataStorage {
    public long itemsCount;
    public Object2LongMap<AEKey> stackData;

    public DataStorage() {
        this.stackData = new Object2LongOpenHashMap<>();
        itemsCount = 0;
    }

    public void update(Object2LongMap<AEKey> stackData, long itemsCount) {
        this.stackData = stackData;
        this.itemsCount = itemsCount;
    }

    public DataStorage(Object2LongMap<AEKey> stackData, long itemCount) {
        this.stackData = stackData;
        this.itemsCount = itemCount;
    }
}
