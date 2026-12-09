package io.kalishak.galacticraftlegacy.data.loot;

import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftItems;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

public class GalacticraftLootPredicates {
    public static final ResourceKey<LootItemCondition> TOOL_IS_STICKY = Constants.key(Registries.PREDICATE, "tool/is_sticky");

    public static void bootstrap(BootstrapContext<LootItemCondition> context) {
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        context.register(
                TOOL_IS_STICKY,
                MatchTool.toolMatches(
                        ItemPredicate.Builder.item().of(items, GalacticraftItems.STICKY_DESH_PICKAXE)
                ).build()
        );
    }
}
