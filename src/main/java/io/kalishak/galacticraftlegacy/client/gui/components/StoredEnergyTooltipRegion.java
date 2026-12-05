package io.kalishak.galacticraftlegacy.client.gui.components;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public class StoredEnergyTooltipRegion extends MutableTooltipRegion<Integer> {
    public StoredEnergyTooltipRegion(@Nullable AbstractWidget parent, int x, int y, int width, int height, Function<Integer, Component> message) {
        super(parent, x, y, width, height, message, 0);
    }
}
