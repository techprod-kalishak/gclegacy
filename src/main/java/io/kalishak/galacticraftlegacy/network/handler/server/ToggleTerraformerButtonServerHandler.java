package io.kalishak.galacticraftlegacy.network.handler.server;

import io.kalishak.galacticraftlegacy.network.payload.ToggleTerraformerButtonPayload;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ToggleTerraformerButtonServerHandler {
    public static void handle(ToggleTerraformerButtonPayload payload, IPayloadContext cxt) {
        cxt.enqueueWork(() -> {
            BlockPos blockPos = payload.pos();
            Level level = cxt.player().level();
            BlockEntity blockEntity = level.getBlockEntity(blockPos);

            if (blockEntity instanceof TerraformerBlockEntity machine) {
                switch (payload.toggleType()) {
                    case TREES -> machine.setTreesDisabled(!machine.areTreesDisabled());
                    case GRASS -> machine.setGrassDisabled(!machine.isGrassDisabled());
                    case BUBBLE -> machine.setBubbleVisibility(!machine.isBubbleVisible());
                    case null -> throw new IllegalArgumentException("No ToggleType was provided");
                }

                machine.onToggle(level, blockEntity);
            } else {
                throw new IllegalStateException("Unexpected block entity: " + blockEntity);
            }

        }).exceptionally(e -> GalacticraftComponents.networkFailureMessage(cxt::disconnect, e));
    }
}
