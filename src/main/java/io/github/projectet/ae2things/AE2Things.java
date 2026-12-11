package io.github.projectet.ae2things;

import appeng.api.AECapabilities;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import com.mojang.logging.LogUtils;
import io.github.projectet.ae2things.compat.ae2wtlib.AE2WTLibCompat;
import io.github.projectet.ae2things.definitions.*;
import io.github.projectet.ae2things.recipe.CrystalGrowthRecipeStatic;
import io.github.projectet.ae2things.storage.DISKCellHandler;
import io.github.projectet.ae2things.storage.IDISKCellItem;
import io.github.projectet.ae2things.util.StorageManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;

@Mod(AE2Things.MOD_ID)
public class AE2Things {

    public static final String MOD_ID = "ae2things";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID , path);
    }

    public static Boolean isAE2WTLibLoaded() {
        return ModList.get().isLoaded("ae2wtlib");
    }

    public AE2Things(IEventBus modBus) {
        CrystalGrowthRecipeStatic.init();

        AE2TComponents.DR.register(modBus);
        AE2TRecipeTypes.DR.register(modBus);
        AE2TRecipeSerializer.DR.register(modBus);
        AE2TItems.DR.register(modBus);
        AE2TBlocks.DR.register(modBus);
        AE2TBlockEntities.DR.register(modBus);
        AE2TMenus.registerPortableDISKMenusIfNeeded();
        AE2TMenus.DR.register(modBus);
        AE2TCreativeTab.DR.register(modBus);


        modBus.addListener(AE2Things::initUpgrades);
        modBus.addListener(AE2Things::initStorageCells);
        modBus.addListener(AE2Things::registerCapabilities);

        //portable DISK item pick up with magnet card support
        if (isAE2WTLibLoaded()) {
            AE2WTLibCompat.init(modBus);
        }

        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            StorageManager.clearCache();
        });
        NeoForge.EVENT_BUS.addListener(this::onEntityLeaveLevel);
        NeoForge.EVENT_BUS.addListener(this::onServerAboutToStart);
    }

    private static void initUpgrades(FMLCommonSetupEvent event) {
        event.enqueueWork(()-> {
            AE2TItems.initUpgrades();
            AE2TItems.initHotKeys();
            Upgrades.add(AEItems.SPEED_CARD, AE2TBlocks.ADVANCED_INSCRIBER, 5);
            Upgrades.add(AEItems.SPEED_CARD, AE2TBlocks.CRYSTAL_GROWTH, 3);
            if (isAE2WTLibLoaded()) {
                AE2WTLibCompat.addUpgrades();
            }
        });
    }

    private static void initStorageCells(FMLCommonSetupEvent event) {
        event.enqueueWork(()->{
            StorageCells.addCellHandler(DISKCellHandler.INSTANCE);
        });
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            AE2TBlockEntities.CRYSTAL_GROWTH_BE.get(),
            (be, side) -> side == null ? be.getInternalInventory().toItemHandler() : be.getExposedInventoryForSide(side).toItemHandler()
        );

        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            AE2TBlockEntities.ADVANCED_INSCRIBER_BE.get(),
            (be, side) -> side == null ? be.getInternalInventory().toItemHandler() : be.getExposedInventoryForSide(side).toItemHandler()
        );

        event.registerBlockEntity(
            AECapabilities.IN_WORLD_GRID_NODE_HOST,
            AE2TBlockEntities.CRYSTAL_GROWTH_BE.get(),
            (be, side) -> be
        );

        event.registerBlockEntity(
            AECapabilities.IN_WORLD_GRID_NODE_HOST,
            AE2TBlockEntities.ADVANCED_INSCRIBER_BE.get(),
            (be, side) -> be
        );
    }

    private void onServerAboutToStart(ServerAboutToStartEvent event){
        StorageManager.ensureDisksDirExists(event.getServer());
    }

    private void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }

        if (event.getEntity() instanceof ItemEntity itemEntity) {
            Entity.RemovalReason reason = itemEntity.getRemovalReason();
            if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
                var stack = itemEntity.getItem();
                if (!stack.isEmpty() && stack.getItem() instanceof IDISKCellItem diskItem) {
                    diskItem.deleteFromStorageAtDestroy(itemEntity);
                }
            }
        }
    }
}
