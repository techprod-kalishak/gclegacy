package io.kalishak.galacticraftlegacy.world.item;

import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.galaxies.celestial.Celestial;
import io.kalishak.galacticraftlegacy.network.payload.OpenChecklistPayload;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.world.item.component.PreLaunchChecklistContent;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PreLaunchChecklistItem extends Item {
    public PreLaunchChecklistItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult use(Level level, Player player, @NonNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        PreLaunchChecklistContent checklistContents = itemStack.getOrDefault(GalacticraftDataComponents.PRE_LAUNCH_CHECKLIST_CONTENTS, createDefault(level.registryAccess()));

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new OpenChecklistPayload(itemStack, checklistContents, hand));
        }

        return InteractionResult.SUCCESS;
    }

    private static PreLaunchChecklistContent createDefault(RegistryAccess registryAccess) {
        Map<Holder<Celestial>, List<PreLaunchChecklistContent.Entry>> map = new HashMap<>();

        Registry<Celestial> celestials = registryAccess.lookupOrThrow(GalacticraftRegistries.Keys.CELESTIAL);
        celestials.registryKeySet().stream()
                .map(celestials::getOrThrow)
                .filter(c -> c.value().checklist().size() > 0)
                .forEach(c -> map.put(
                        c,
                        c.value()
                                .checklist()
                                .stream()
                                .map(entryHolder -> new PreLaunchChecklistContent.Entry(entryHolder, false))
                                .collect(Collectors.toCollection(ArrayList::new)))
                );

        return new PreLaunchChecklistContent(map);
    }
}
