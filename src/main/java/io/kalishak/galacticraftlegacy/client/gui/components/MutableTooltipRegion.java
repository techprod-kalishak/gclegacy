package io.kalishak.galacticraftlegacy.client.gui.components;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public class MutableTooltipRegion<T> extends TooltipRegion {
    private @Nullable T changingValue;

    public MutableTooltipRegion(@Nullable AbstractWidget parent, int x, int y, int width, int height, Function<T, Component> message, @Nullable T initialValue) {
        super(parent, x, y, width, height, message.apply(initialValue));
        this.changingValue = initialValue;
    }

    public MutableTooltipRegion(AbstractWidget parent, Function<T, Component> message, @Nullable T initialValue) {
        super(parent, message.apply(initialValue));
        this.changingValue = initialValue;
    }

    public void extractNewValue(T value) {
        this.changingValue = value;
    }
}
