package de.crafty.skylife.network;

import de.crafty.skylife.SkyLife;
import de.crafty.skylife.network.payload.SkyLifeClientEventPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;

public class SkyLifeNetworkManager {

    //Server to Client

    //Client Events
    public static final Identifier CLIENT_EVENT_PACKET_ID = Identifier.fromNamespaceAndPath(SkyLife.MODID, "client_update");

    public static void registerPackets(){
        PayloadTypeRegistry.clientboundPlay().register(SkyLifeClientEventPayload.ID, SkyLifeClientEventPayload.CODEC);
    }

}
