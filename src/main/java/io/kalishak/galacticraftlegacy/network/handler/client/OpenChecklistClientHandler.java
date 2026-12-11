package io.kalishak.galacticraftlegacy.network.handler.client;

import io.kalishak.galacticraftlegacy.client.gui.screens.PreLaunchChecklistScreen;
import io.kalishak.galacticraftlegacy.network.payload.OpenChecklistPayload;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class OpenChecklistClientHandler {
    public static void handle(OpenChecklistPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            mc.gui.setScreen(new PreLaunchChecklistScreen(context.player(), payload.checklistItem(), payload.hand(), payload.checklistContent()));

        }).exceptionally(e -> GalacticraftComponents.networkFailureMessage(context::disconnect, e));
    }
}
