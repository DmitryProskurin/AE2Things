package io.github.projectet.ae2things.util;

import appeng.api.stacks.AEKey;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.projectet.ae2things.AE2Things;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;

import java.util.*;

public class DISKCodecs {

    private record StoredEntry(AEKey key, long amount) {
        static final Codec<StoredEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                AEKey.CODEC.fieldOf("key").forGetter(StoredEntry::key),
                Codec.LONG.fieldOf("amount").forGetter(StoredEntry::amount)
        ).apply(instance, StoredEntry::new));
    }

    private static final Codec<Optional<StoredEntry>> SAFE_ENTRY_CODEC = Codec.of(
            StoredEntry.CODEC.comap(Optional::orElseThrow),
            new Decoder<>() {
                @Override
                public <T> DataResult<Pair<Optional<StoredEntry>, T>> decode(DynamicOps<T> ops, T input) {
                    DataResult<Pair<StoredEntry, T>> decoded = StoredEntry.CODEC.decode(ops, input);
                    if (decoded.result().isPresent()) {
                        Pair<StoredEntry, T> pair = decoded.result().get();
                        return DataResult.success(Pair.of(Optional.of(pair.getFirst()), pair.getSecond()));
                    }
                    decoded.error().ifPresent(err ->
                            AE2Things.LOGGER.warn("Skipped invalid stored entry on disk: {}", err.message())
                    );
                    return DataResult.success(Pair.of(Optional.empty(), ops.empty()));
                }
            }
    );

    public static final Codec<DataStorage> DATA_STORAGE_CODEC = SAFE_ENTRY_CODEC.listOf()
            .fieldOf("data")
            .codec()
            .xmap(
                    list -> {
                        Object2LongMap<AEKey> map = new Object2LongOpenHashMap<>();
                        long totalItems = 0;
                        for (Optional<StoredEntry> opt : list) {
                            if (opt.isPresent()) {
                                StoredEntry entry = opt.get();
                                if (entry.amount() > 0) {
                                    map.put(entry.key(), entry.amount());
                                    totalItems += entry.amount();
                                }
                            }
                        }
                        return new DataStorage(map, totalItems);
                    },
                    storage -> {
                        var map = storage.stackData();
                        List<Optional<StoredEntry>> list = new ArrayList<>(map.size());
                        for (var entry : map.object2LongEntrySet()) {
                            if (entry.getLongValue() > 0) {
                                list.add(Optional.of(new StoredEntry(entry.getKey(), entry.getLongValue())));
                            }
                        }
                        return list;
                    }
            );
}
