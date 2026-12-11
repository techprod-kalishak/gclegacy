/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.network;

import io.kalishak.galacticraftlegacy.network.handler.client.*;
import io.kalishak.galacticraftlegacy.network.handler.server.*;
import io.kalishak.galacticraftlegacy.network.payload.*;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class GalacticraftNetworkHandler {
    public static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1.0");

        registrar.playBidirectional(
                ToggleGearInventoryPayload.TYPE,
                ToggleGearInventoryPayload.STREAM_CODEC,
                ToggleGearInventoryServerHandler::handleServer,
                ToggleGearInventoryClientHandler::handleClient
        );

        registrar.playToServer(
                ToggleSensorGlassesPayload.TYPE,
                ToggleSensorGlassesPayload.STREAM_CODEC,
                ToggleSensorGlassesServerHandler::handleServer
        );
        registrar.playToServer(
                MoveVehiclePagePayload.TYPE,
                MoveVehiclePagePayload.STREAM_CODEC,
                MoveVehiclePageServerHandler::handleServer
        );
        registrar.playToServer(
                UnlockSchematicPayload.TYPE,
                UnlockSchematicPayload.STREAM_CODEC,
                UnlockSchematicServerHandler::handleServer
        );

        registrar.playToClient(
                UpdateFluidNodeNetworkPayload.TYPE,
                UpdateFluidNodeNetworkPayload.STREAM_CODEC,
                UpdateFluidNodeNetworkClientHandler::handleClient
        );
        registrar.playToClient(
                UpdateEnergyNodeNetworkPayload.TYPE,
                UpdateEnergyNodeNetworkPayload.STREAM_CODEC,
                UpdateEnergyNodeNetworkClientHandler::handleClient
        );
        registrar.playToClient(
                OpenGalaxySelectionScreenPayload.TYPE,
                OpenGalaxySelectionScreenPayload.STREAM_CODEC,
                OpenGalaxySelectionScreenClientHandler::handle
        );
        registrar.playToClient(
                OpenChecklistPayload.TYPE,
                OpenChecklistPayload.STREAM_CODEC,
                OpenChecklistClientHandler::handle
        );

        registrar.playToServer(
                ToggleMachineButtonPayload.TYPE,
                ToggleMachineButtonPayload.STREAM_CODEC,
                ToggleMachineButtonServerHandler::handle
        );
        registrar.playToServer(
                ToggleTerraformerButtonPayload.TYPE,
                ToggleTerraformerButtonPayload.STREAM_CODEC,
                ToggleTerraformerButtonServerHandler::handle
        );
        registrar.playToServer(
                EditChecklistPayload.TYPE,
                EditChecklistPayload.STREAM_CODEC,
                EditChecklistServerHandler::handle
        );
    }
}
