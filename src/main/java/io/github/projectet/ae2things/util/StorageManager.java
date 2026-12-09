package io.github.projectet.ae2things.util;

import appeng.api.stacks.AEKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.projectet.ae2things.AE2Things;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class StorageManager extends SavedData {
    private final Map<UUID, DataStorage> disks;

    public StorageManager() {
        disks = new HashMap<>();
    }

    public static final Codec<StorageManager> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DISKCodecs.DISK_MAP_CODEC.fieldOf("disks").forGetter(data -> data.disks)
        ).apply(instance, StorageManager::new));

    public static final SavedDataType<StorageManager> TYPE = new SavedDataType<>(
            AE2Things.id("disk_manager"),
            StorageManager::new,
            CODEC,
            null
    );

    private StorageManager(Map<UUID, DataStorage> disks) {
        Objects.requireNonNull(disks, "'disks' cannot be null");

        this.disks = disks;
    }

    public void updateDisk(UUID uuid, DataStorage dataStorage) {
        disks.put(uuid, dataStorage);
        setDirty();
    }

    public void removeDisk(UUID uuid) {
        disks.remove(uuid);
        setDirty();
    }

    public boolean hasUUID(UUID uuid) {
        return disks.containsKey(uuid);
    }

    public DataStorage getOrCreateDisk(UUID uuid) {
        if(!disks.containsKey(uuid)) {
            updateDisk(uuid, new DataStorage());
        }
        return disks.get(uuid);
    }

    public void modifyDisk(UUID diskID, Object2LongMap<AEKey> stackData, long itemsCount) {
        DataStorage diskToModify = getOrCreateDisk(diskID);
        diskToModify.update(stackData, itemsCount);

        updateDisk(diskID, diskToModify);
    }

    @Nullable
    public static StorageManager getInstance() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) {
            return null;
        }
        ServerLevel world = server.overworld();
        return world.getDataStorage().computeIfAbsent(TYPE);
    }
}
