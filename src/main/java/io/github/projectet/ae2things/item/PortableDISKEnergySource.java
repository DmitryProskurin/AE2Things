package io.github.projectet.ae2things.item;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.energy.IEnergySource;
import appeng.items.tools.powered.AbstractPortableCell;
import net.minecraft.world.item.ItemStack;

public record PortableDISKEnergySource(ItemStack stack, AbstractPortableCell item) implements IEnergySource {
    @Override
    public double extractAEPower(double amt, Actionable mode, PowerMultiplier usePowerMultiplier) {
        double multiplied = usePowerMultiplier.multiply(amt);
        double extracted = item.extractAEPower(stack, multiplied, mode);
        return usePowerMultiplier.divide(extracted);
    }
}
