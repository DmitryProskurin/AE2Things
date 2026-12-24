package io.github.projectet.ae2things.client;

import appeng.client.InitScreens;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import io.github.projectet.ae2things.AE2Things;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableDISKMenu;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableDISKScreen;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableMagnetMenu;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableMagnetScreen;
import io.github.projectet.ae2things.datagen.providers.AE2TModelsProvider;
import io.github.projectet.ae2things.gui.DISKItemTintSource;
import io.github.projectet.ae2things.gui.PortableDISKItemTintSource;
import io.github.projectet.ae2things.gui.crystalGrowth.CrystalGrowthMenu;
import io.github.projectet.ae2things.gui.crystalGrowth.CrystalGrowthRootPanel;
import io.github.projectet.ae2things.recipe.CrystalGrowthRecipeStatic;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod(value = AE2Things.MOD_ID, dist = Dist.CLIENT)
public class AE2ThingsClient {

    public AE2ThingsClient(IEventBus modBus){
        CrystalGrowthRecipeStatic.initClientEvents();
        modBus.addListener(AE2ThingsClient::registerItemColors);
        modBus.addListener(AE2ThingsClient::gatherClientData);
        modBus.addListener(AE2ThingsClient::registerScreens);
    }

    public static void registerScreens(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> registerMenuScreens(
                (type, constructor) -> helper.register(BuiltInRegistries.MENU.getKey(type), constructor)));
    }

    private static void registerMenuScreens(InitScreens.ScreenRegistrar registrar) {
        InitScreens.register(registrar, CrystalGrowthMenu.CRYSTAL_GROWTH_SHT, CrystalGrowthRootPanel::new, "/screens/crystal_growth.json");
        if (AE2Things.isAE2WTLibLoaded()) {
            InitScreens.register(registrar,
                PortableDISKMenu.PORTABLE_DISK_MENU_TYPE,
                PortableDISKScreen::new,
                "/screens/terminals/portable_item_cell.json"
            );
            InitScreens.register(registrar,
                    PortableMagnetMenu.PORTABLE_MAGNET_MENU_TYPE,
                    PortableMagnetScreen::new,
                    "/screens/wtlib/magnet.json"
            );
        }
    }

    private static void registerItemColors(RegisterEvent event) {
        event.register(
                ClientRegistries.ITEM_TINT_SOURCE_TYPE,
                helper-> helper.register(AE2Things.id("storage_disk"), DISKItemTintSource.MAP_CODEC));
        event.register(
                ClientRegistries.ITEM_TINT_SOURCE_TYPE,
                helper -> helper.register(AE2Things.id("portable_storage_disk"), PortableDISKItemTintSource.MAP_CODEC));
    }

    private static void gatherClientData(GatherDataEvent.Client event) {
        event.addProvider(AE2TModelsProvider::new);
    }
}
