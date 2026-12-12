package namelessju.snotscounter.client;

import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PlayerLocationHandler
{
    private static final Vec3 SNOTS_COORDINATES = new Vec3(32.5, 46.5, -496.5);
    private static final AABB SNOTS_AABB = AABB.ofSize(SNOTS_COORDINATES, 9, 10, 9);

    private boolean isInDeepCaverns = false;

    public void handleLocationPacket(ClientboundLocationPacket packet)
    {
        isInDeepCaverns = false;

        SnotsCounterClient.LOGGER.debug("[{}] Location packet received", PlayerLocationHandler.class.getSimpleName());

        String serverTypeName = null;
        if (packet.getServerType().isPresent()) serverTypeName = packet.getServerType().get().name();
        boolean isSkyBlock = "SKYBLOCK".equals(serverTypeName);
        SnotsCounterClient.LOGGER.debug("[{}] -> is SkyBlock: {} (mode name: \"{}\")", PlayerLocationHandler.class.getSimpleName(),
            isSkyBlock, serverTypeName
        );
        if (!isSkyBlock) return;

        String mode = null;
        if (packet.getMode().isPresent()) mode = packet.getMode().get();
        if ("mining_2".equals(mode)) isInDeepCaverns = true; // why did Hypixel not update the ID with the rework :(
        SnotsCounterClient.LOGGER.debug("[{}] -> is Deep Caverns: {} (mode name: \"{}\")", PlayerLocationHandler.class.getSimpleName(),
            isInDeepCaverns, mode
        );
    }

    public boolean isInDeepCaverns()
    {
        return isInDeepCaverns;
    }

    public boolean isNearSnots()
    {
        return isInDeepCaverns && isNearSnotsCoordinates();
    }

    private boolean isNearSnotsCoordinates()
    {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return false;
        return SNOTS_AABB.contains(player.position());
    }
}