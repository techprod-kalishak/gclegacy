package io.kalishak.galacticraftlegacy.network.handler.server;

import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.network.payload.EditChecklistPayload;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class EditChecklistServerHandler {
    public static void handle(EditChecklistPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack stack = player.getInventory().getItem(payload.slot());

            if (stack.is(GalacticraftItems.PRE_LAUNCH_CHECKLIST)) {
                stack.set(GalacticraftDataComponents.PRE_LAUNCH_CHECKLIST_CONTENTS, payload.checklistContent());
            }

        }).exceptionally(e -> GalacticraftComponents.networkFailureMessage(context::disconnect, e));
    }
}
