// Based on code from AE2WirelessTerminalLibrary by mari_023 (MIT License)
package io.github.projectet.ae2things.compat.ae2wtlib.menu;

import appeng.api.config.FuzzyMode;
import appeng.api.config.IncludeExclude;
import appeng.api.stacks.AEKeyType;
import appeng.util.ConfigInventory;
import appeng.util.prioritylist.IPartitionList;
import de.mari_023.ae2wtlib.ValueIOHelper;
import de.mari_023.ae2wtlib.api.AE2wtlibComponents;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueOutput;

import java.util.function.Supplier;

import static de.mari_023.ae2wtlib.ValueIOHelper.fromComponent;

public class PortableMagnetHost {
    public final ConfigInventory pickupConfig = ConfigInventory.configTypes(27).changeListener(this::updatePickupFilter)
            .supportedTypes(AEKeyType.items()).build();
    public final ConfigInventory insertConfig = ConfigInventory.configTypes(27).changeListener(this::updateInsertFilter)
            .supportedTypes(AEKeyType.items()).build();

    private IPartitionList pickupFilter = createFilter(pickupConfig);
    private IPartitionList insertFilter = createFilter(insertConfig);

    private final Player player;
    private final Supplier<ItemStack> itemSupplier;

    public PortableMagnetHost(Player player, Supplier<ItemStack> itemStack) {
        this.player = player;
        this.itemSupplier = itemStack;
        pickupConfig.readFromChildTag(fromComponent(player, getStack(), AE2wtlibComponents.PICKUP_CONFIG), "");
        insertConfig.readFromChildTag(fromComponent(player, getStack(), AE2wtlibComponents.INSERT_CONFIG), "");
    }

    private IPartitionList createFilter(ConfigInventory config) {
        IPartitionList.Builder builder = IPartitionList.builder();
        builder.fuzzyMode(FuzzyMode.IGNORE_ALL);
        for (int x = 0; x < config.size(); x++) {
            builder.add(config.getKey(x));
        }
        return builder.build();
    }

    private void updatePickupFilter() {
        pickupFilter = createFilter(pickupConfig);
        TagValueOutput tagValueOutput = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        pickupConfig.writeToChildTag(tagValueOutput, "");
        getStack().set(AE2wtlibComponents.PICKUP_CONFIG, tagValueOutput.buildResult());
    }

    private void updateInsertFilter() {
        insertFilter = createFilter(insertConfig);
        TagValueOutput tagValueOutput = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        insertConfig.writeToChildTag(tagValueOutput, "");
        getStack().set(AE2wtlibComponents.INSERT_CONFIG, tagValueOutput.buildResult());
    }

    public IPartitionList getPickupFilter() {
        return pickupFilter;
    }

    public IncludeExclude getPickupMode() {
        return getStack().getOrDefault(AE2wtlibComponents.PICKUP_MODE, IncludeExclude.BLACKLIST);
    }

    public void togglePickupMode() {
        getStack().set(AE2wtlibComponents.PICKUP_MODE,
                toggle(getStack().getOrDefault(AE2wtlibComponents.PICKUP_MODE, IncludeExclude.BLACKLIST)));
    }

    public IPartitionList getInsertFilter() {
        return insertFilter;
    }

    public IncludeExclude getInsertMode() {
        return getStack().getOrDefault(AE2wtlibComponents.INSERT_MODE, IncludeExclude.BLACKLIST);
    }

    public void toggleInsertMode() {
        getStack().set(AE2wtlibComponents.INSERT_MODE,
                toggle(getStack().getOrDefault(AE2wtlibComponents.INSERT_MODE, IncludeExclude.BLACKLIST)));
    }

    private ItemStack getStack() {
        return this.itemSupplier.get();
    }

    public IncludeExclude toggle(IncludeExclude includeExclude) {
        return switch (includeExclude) {
            case WHITELIST -> IncludeExclude.BLACKLIST;
            case BLACKLIST -> IncludeExclude.WHITELIST;
        };
    }

    public void copyUp() {
        pickupConfig.readFromChildTag(fromComponent(this.player, getStack(), AE2wtlibComponents.INSERT_CONFIG), "");
    }

    public void copyDown() {
        insertConfig.readFromChildTag(fromComponent(this.player, getStack(), AE2wtlibComponents.PICKUP_CONFIG), "");
    }

    public void switchInsertPickup() {
        TagValueOutput pickupTVO = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        TagValueOutput insertTVO = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);

        pickupConfig.writeToChildTag(pickupTVO, "");
        getStack().set(AE2wtlibComponents.INSERT_CONFIG, pickupTVO.buildResult());

        insertConfig.writeToChildTag(insertTVO, "");
        getStack().set(AE2wtlibComponents.PICKUP_CONFIG, insertTVO.buildResult());

        pickupConfig.readFromChildTag(ValueIOHelper.fromTag(this.player, insertTVO.buildResult()), "");
        insertConfig.readFromChildTag(ValueIOHelper.fromTag(this.player, pickupTVO.buildResult()), "");
    }
}
