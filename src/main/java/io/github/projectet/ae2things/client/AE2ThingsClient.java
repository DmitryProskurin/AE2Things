package io.github.projectet.ae2things.client;

import appeng.client.InitScreens;
import io.github.projectet.ae2things.AE2Things;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableDISKMenu;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableDISKScreen;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableMagnetMenu;
import io.github.projectet.ae2things.compat.ae2wtlib.menu.PortableMagnetScreen;
import io.github.projectet.ae2things.datagen.providers.AE2TModelsProvider;
import io.github.projectet.ae2things.gui.DISKItemTintSource;
import io.github.projectet.ae2things.gui.PortableDISKItemTintSource;
import io.github.projectet.ae2things.gui.advancedInscriber.AdvancedInscriberMenu;
import io.github.projectet.ae2things.gui.advancedInscriber.AdvancedInscriberRootPanel;
import io.github.projectet.ae2things.gui.crystalGrowth.CrystalGrowthMenu;
import io.github.projectet.ae2things.gui.crystalGrowth.CrystalGrowthRootPanel;
import io.github.projectet.ae2things.recipe.CrystalGrowthRecipeStatic;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@Mod(value = AE2Things.MOD_ID, dist = Dist.CLIENT)
public class AE2ThingsClient {

    public AE2ThingsClient(IEventBus modBus){
        CrystalGrowthRecipeStatic.initClientEvents();
        modBus.addListener(this::registerItemColors);
        modBus.addListener(this::gatherClientData);
        modBus.addListener(this::registerMenuScreens);
    }

    private void registerMenuScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(event, AdvancedInscriberMenu.ADVANCED_INSCRIBER_SHT, AdvancedInscriberRootPanel::new, "/screens/advanced_inscriber.json");
        InitScreens.register(event, CrystalGrowthMenu.CRYSTAL_GROWTH_SHT, CrystalGrowthRootPanel::new, "/screens/crystal_growth.json");
        if (AE2Things.isAE2WTLibLoaded()) {
            InitScreens.register(event,
                PortableDISKMenu.PORTABLE_DISK_MENU_TYPE,
                PortableDISKScreen::new,
                "/screens/terminals/portable_item_cell.json"
            );
            InitScreens.register(event,
                    PortableMagnetMenu.PORTABLE_MAGNET_MENU_TYPE,
                    PortableMagnetScreen::new,
                    "/screens/wtlib/magnet.json"
            );
        }
    }

    private void registerItemColors(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(AE2Things.id("storage_disk"), DISKItemTintSource.MAP_CODEC);
        event.register(AE2Things.id("portable_storage_disk"), PortableDISKItemTintSource.MAP_CODEC);
    }

    private void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider((output, lookupProvider) -> new AE2TModelsProvider(output, AE2Things.MOD_ID));
    }
}
