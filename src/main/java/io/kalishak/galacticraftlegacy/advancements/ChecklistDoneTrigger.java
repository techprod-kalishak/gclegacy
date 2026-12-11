/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.attachment.AttachmentHelper;
import io.kalishak.galacticraftlegacy.component.ChecklistEntry;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.transfer.entity.SpaceGearEquipment;
import io.kalishak.galacticraftlegacy.world.entity.GearEquipmentSlot;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.Optional;

public class ChecklistDoneTrigger extends SimpleCriterionTrigger<ChecklistDoneTrigger.TriggerInstance> {
    @Override
    public @NonNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, ResourceKey<ChecklistEntry> entry) {
        SpaceGearEquipment provider = AttachmentHelper.getGearInventory(player).getGearEquipment();
        Optional<ChecklistEntry> checklistEntry = player.registryAccess()
                .lookup(GalacticraftRegistries.Keys.CHECKLIST)
                .flatMap(registry -> registry.get(entry))
                .map(Holder.Reference::value);

        if (!provider.isEmpty() && checklistEntry.isPresent()) {
            trigger(player, triggerInstance -> triggerInstance.matches(provider, checklistEntry.get()));
        }
    }

    public record TriggerInstance(Optional<Holder<LootItemCondition>> player, ResourceKey<ChecklistEntry> entry) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                LootItemCondition.CODEC.optionalFieldOf("playerName").forGetter(TriggerInstance::player),
                ResourceKey.codec(GalacticraftRegistries.Keys.CHECKLIST).fieldOf("checklistEntry").forGetter(TriggerInstance::entry)
        ).apply(instance, ChecklistDoneTrigger.TriggerInstance::new));

        @SuppressWarnings("unused")
        public static Criterion<TriggerInstance> hasChecklistCompleted(ResourceKey<ChecklistEntry> entry) {
            return GalacticraftCriteriaTriggers.CHECKLIST_CHECK.get().createCriterion(new TriggerInstance(Optional.empty(), entry));
        }

        public boolean matches(SpaceGearEquipment gearInventory, ChecklistEntry entry) {
            for (Map.Entry<GearEquipmentSlot, ItemPredicate> mapEntry : entry.requiredItems().entrySet()) {
                ItemStack stack = gearInventory.get(mapEntry.getKey());

                if (stack.isEmpty() || !mapEntry.getValue().test(stack)) {
                    return false;
                }
            }

            return true;
        }
    }
}
