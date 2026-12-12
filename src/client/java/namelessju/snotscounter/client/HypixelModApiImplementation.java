package namelessju.snotscounter.client;

import net.hypixel.modapi.HypixelModAPI;
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;

public class HypixelModApiImplementation
{
    private HypixelModApiImplementation() {}

    public static void init(SnotsCounterClient mod)
    {
        HypixelModAPI modApi = HypixelModAPI.getInstance();

        modApi.subscribeToEventPacket(ClientboundLocationPacket.class);
        modApi.createHandler(ClientboundLocationPacket.class, mod.playerLocationHandler::handleLocationPacket);

        SnotsCounterClient.LOGGER.debug("[{}] Initialized", HypixelModApiImplementation.class.getSimpleName());
    }
}