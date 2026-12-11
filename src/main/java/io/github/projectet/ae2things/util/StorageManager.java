package io.github.projectet.ae2things.util;

import appeng.api.stacks.AEKey;
import io.github.projectet.ae2things.AE2Things;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class StorageManager{
    private static final Map<UUID, DataStorage> DISK_CACHE = new ConcurrentHashMap<>();

    private static SavedData.Factory<DataStorage> createTypeForUUID() {
        return new SavedData.Factory<>(() -> new DataStorage(), DataStorage::load);
    }

    private static String createNameForUUID(UUID uuid) {
        return String.format("%s/disks/%s", AE2Things.MOD_ID, uuid);
    }

    public static void ensureDisksDirExists(MinecraftServer server) {
        Path disksDir = server.getWorldPath(LevelResource.ROOT)
                .resolve("data")
                .resolve(AE2Things.MOD_ID)
                .resolve("disks");
        try {
            Files.createDirectories(disksDir);
        } catch (Exception e) {
            var message = String.format("Failed to create disks directory: '%s'", disksDir);
            AE2Things.LOGGER.error(message, e);
            throw new RuntimeException(message, e);
        }
    }

    public static boolean hasUUID(UUID uuid, MinecraftServer server) {
        if (server == null || !server.isSameThread()) {
            return false;
        }

        var cachedDataStorage = DISK_CACHE.get(uuid);
        if (cachedDataStorage != null) { return true; }

        var mcDataStorage = server.overworld().getDataStorage();
        var type = createTypeForUUID();
        var name = createNameForUUID(uuid);
        var individual = mcDataStorage.get(type, name);
        if (individual != null) {
            DISK_CACHE.put(uuid, individual);
            return true;
        }

        if (isLegacyStorageManagerFileExisted(server)) {
            var legacyManager = getLegacyStorageManager(server);
            return legacyManager.hasUUID(uuid);
        }
        return false;
    }

    public static DataStorage getOrMigrateDisk(UUID uuid) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) {
            return new DataStorage();
        }
        var individual = DISK_CACHE.get(uuid);
        if (individual != null) { return individual; }

        var mcDataStorage = server.overworld().getDataStorage();
        var type = createTypeForUUID();
        var name = createNameForUUID(uuid);
        individual = mcDataStorage.get(type, name);
        if (individual != null) {
            DISK_CACHE.put(uuid, individual);
            return individual;
        }

        if (isLegacyStorageManagerFileExisted(server)) {
            var legacyManager = getLegacyStorageManager(server);
            if (legacyManager.hasUUID(uuid)) {
                var legacyData = legacyManager.getDisk(uuid);

                if (legacyData != null) {
                    var registryAccess = server.registryAccess();
                    var amounts = legacyData.stackAmounts;
                    Object2LongMap<AEKey> storedAmounts = new Object2LongOpenHashMap<>(amounts.length);
                    int len = Math.min(amounts.length, legacyData.stackKeys.size());
                    long totalAmount = 0;
                    for (int i = 0; i < len; i++) {
                        var amount = amounts[i];
                        AEKey key = AEKey.fromTagGeneric(registryAccess, legacyData.stackKeys.getCompound(i));

                        if (amount <= 0 || key == null) {
                            continue;
                        } else {
                            storedAmounts.put(key, amount);
                            totalAmount += amount;
                        }
                    }
                    individual = new DataStorage(storedAmounts, totalAmount);
                    individual.setDirty();
                    legacyManager.removeDisk(uuid);
                }
            }
        }
        if (individual == null) {
            individual = new DataStorage();
        }

        mcDataStorage.set(name, individual);
        DISK_CACHE.put(uuid, individual);
        return individual;
    }

    private static io.github.projectet.ae2things.util.legacy.StorageManager getLegacyStorageManager(MinecraftServer server) {
        return io.github.projectet.ae2things.util.legacy.StorageManager.getInstance();
    }

    private static boolean isLegacyStorageManagerFileExisted(MinecraftServer server) {
        return io.github.projectet.ae2things.util.legacy.StorageManager.isFileExisted(server);
    }

    public static void deleteDISK(UUID uuid, MinecraftServer server) {
        if (server == null || !server.isSameThread()) {
            return;
        }

        var name = createNameForUUID(uuid);
        var mcDataStorage = server.overworld().getDataStorage();

        var cached = DISK_CACHE.remove(uuid);
        if (cached != null) {
            cached.setDirty(false);
        }

        var existing = mcDataStorage.get(createTypeForUUID(), name);
        if (existing != null) {
            existing.setDirty(false);
        }
        mcDataStorage.set(name, null);

        if (isLegacyStorageManagerFileExisted(server)) {
            getLegacyStorageManager(server).removeDisk(uuid);
        }

        Path worldDir = server.getWorldPath(LevelResource.ROOT);
        Path diskFile = worldDir.resolve("data")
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
        DISK_CACHE.clear();
    }
}