package io.github.projectet.ae2things.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import io.github.projectet.ae2things.AE2Things;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class StorageManager {
    private static final Cache<UUID, DataStorage> DISK_CACHE = CacheBuilder.newBuilder()
            .expireAfterAccess(5, TimeUnit.MINUTES)
            .build();

    private static SavedDataType<DataStorage> createTypeForUUID(UUID uuid) {
        return new SavedDataType<>(
            AE2Things.id("disks/" + uuid),
            DataStorage::new,
            DataStorage.CODEC,
            null
        );
    }

    public static boolean hasUUID(UUID uuid, MinecraftServer server) {
        if (server == null || !server.isSameThread()) {
            return false;
        }

        var cachedDataStorage = DISK_CACHE.getIfPresent(uuid);
        if (cachedDataStorage != null) { return true; }

        var mcDataStorage = server.overworld().getDataStorage();
        var type = createTypeForUUID(uuid);
        var dataStorage = mcDataStorage.get(type);
        if (dataStorage != null) {
            DISK_CACHE.put(uuid, dataStorage);
            return true;
        }

        return false;
    }

    public static DataStorage getOrCreateDISK(UUID uuid) {
        DataStorage cached = DISK_CACHE.getIfPresent(uuid);
        if (cached != null) {
            return cached;
        }

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) {
            return new DataStorage();
        }

        var type = createTypeForUUID(uuid);
        DataStorage loaded = server.overworld().getDataStorage().computeIfAbsent(type);
        DISK_CACHE.put(uuid, loaded);
        return loaded;
    }

    public static void deleteDISK(UUID uuid, MinecraftServer server) {
        if (server == null || !server.isSameThread()) {
            return;
        }

        var dataStorage = DISK_CACHE.getIfPresent(uuid);
        if (dataStorage != null) {
            dataStorage.setDirty(false);
            DISK_CACHE.invalidate(uuid);
        }

        Path worldDir = server.getWorldPath(LevelResource.ROOT);
        Path overworldDir = DimensionType.getStorageFolder(Level.OVERWORLD, worldDir);
        Path diskFile = overworldDir.resolve("data")
                .resolve(AE2Things.MOD_ID)
                .resolve("disks")
                .resolve(uuid + ".dat");

        try {
            if (!Files.exists(diskFile)) {
                AE2Things.LOGGER.warn("File for DISK does not exist: {}", diskFile);
            }
            Files.deleteIfExists(diskFile);
        } catch (IOException e) {
            AE2Things.LOGGER.error("Failed to delete disk file for UUID: {}", uuid, e);
        } catch  (Exception e) {
            AE2Things.LOGGER.error("Unexpected error while deleting disk file for UUID: {}", uuid, e);
        }
    }

    public static void clearCache() {
        DISK_CACHE.invalidateAll();
    }
}
