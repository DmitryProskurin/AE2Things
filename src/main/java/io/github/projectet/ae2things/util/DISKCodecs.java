package io.github.projectet.ae2things.util;

import appeng.api.stacks.AEKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.core.UUIDUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DISKCodecs {

    private record StoredEntry(AEKey key, long amount) {
        static final Codec<StoredEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                AEKey.CODEC.fieldOf("key").forGetter(StoredEntry::key),
                Codec.LONG.fieldOf("amount").forGetter(StoredEntry::amount)
        ).apply(instance, StoredEntry::new));
    }

    public static final Codec<Object2LongMap<AEKey>> STORED_AMOUNTS_CODEC = StoredEntry.CODEC.listOf().xmap(
            list -> {
                Object2LongMap<AEKey> map = new Object2LongOpenHashMap<>();
                for (StoredEntry entry : list) {
                    if (entry.amount() > 0) {
                        map.put(entry.key(), entry.amount());
                    }
                }
                return map;
            },
            map -> {
                List<StoredEntry> list = new ArrayList<>(map.size());
                for (var entry : map.object2LongEntrySet()) {
                    if (entry.getLongValue() > 0) {
                        list.add(new StoredEntry(entry.getKey(), entry.getLongValue()));
                    }
                }
                return list;
            }
    );

    public record DiskData(UUID uuid, Object2LongMap<AEKey> data, long itemsCount) {
        public static final Codec<DiskData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("uuid").forGetter(DiskData::uuid),
                STORED_AMOUNTS_CODEC.fieldOf("data").forGetter(DiskData::data),
                Codec.LONG.fieldOf("itemsCount").forGetter(DiskData::itemsCount)
        ).apply(instance, DiskData::new));
    }

    public static final Codec<Map<UUID, DataStorage>> DISK_MAP_CODEC = DiskData.CODEC.listOf().xmap(
            list -> {
                Map<UUID, DataStorage> result = new HashMap<>(list.size());
                for (DiskData disk : list) {
                    result.put(disk.uuid(), new DataStorage(disk.data(), disk.itemsCount()));
                }
                return result;
            },
            map -> {
                List<DiskData> list = new ArrayList<>(map.size());
                map.forEach((uuid, storage) -> list.add(new DiskData(uuid, storage.stackData, storage.itemsCount)));
                return list;
            }
    );
}
