package io.kalishak.galacticraftlegacy.world.item;

import net.minecraft.core.HolderSet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.stream.Stream;

public record HolderSetStack(HolderSet<Item> holders, int count) {
    public Stream<ItemStack> toStack() {
        return this.holders.stream().map(holder -> new ItemStack(holder, this.count));
    }

    public ItemStack randomStack(RandomSource random) {
        return this.holders.getRandomElement(random)
                .map(holder -> new ItemStack(holder, this.count))
                .orElse(ItemStack.EMPTY);
    }
}
