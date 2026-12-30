package gregtechmod.common.network;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_Log;
import gregtechmod.common.network.packet.FluidInventoryPacket;
import gregtechmod.common.network.packet.GT_Packet;
import gregtechmod.common.network.packet.GT_SoundPacket;
import gregtechmod.common.network.packet.GT_TileEntityPacket;
import gregtechmod.common.network.packet.MachineUIPacket;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * 1.12.2 channels for the 4.16.44 packets.
 * Registration uses the public wrapper. The 1.7 reflection into FMLEmbeddedChannel is gone.
 */
public final class GT_NetworkHandler implements Runnable {
	public static final SimpleNetworkWrapper GENERIC_CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("gregtech");
	public static final SimpleNetworkWrapper TILEENTITY_PACKET_CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("GTTile");
	public static final SimpleNetworkWrapper SOUND_PACKET_CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("GTSound");

	@Override
	public void run() {
		GENERIC_CHANNEL.registerMessage(GT_PacketHandler.INSTANCE, MachineUIPacket.class, 0, Side.CLIENT);
		GENERIC_CHANNEL.registerMessage(GT_PacketHandler.INSTANCE, FluidInventoryPacket.class, 1, Side.CLIENT);
		TILEENTITY_PACKET_CHANNEL.registerMessage(GT_PacketHandler.INSTANCE, GT_TileEntityPacket.class, 0, Side.CLIENT);
		SOUND_PACKET_CHANNEL.registerMessage(GT_PacketHandler.INSTANCE, GT_SoundPacket.class, 0, Side.CLIENT);
	}

	public static <T extends GT_Packet> void sendPacket(T packet, EntityPlayerMP receiver) {
		if (packet == null || receiver == null) {
			return;
		}
		if (GregTech_API.DEBUG_MODE && GregTech_API.SECONDARY_DEBUG_MODE) {
			GT_Log.log.info("Packet '" + packet.getClass().getSimpleName() + "' been sent to '" + receiver.getName() + "' data: " + packet.toString());
		}
		if (packet instanceof GT_TileEntityPacket) {
			TILEENTITY_PACKET_CHANNEL.sendTo(packet, receiver);
		} else if (packet instanceof GT_SoundPacket) {
			SOUND_PACKET_CHANNEL.sendTo(packet, receiver);
		} else {
			GENERIC_CHANNEL.sendTo(packet, receiver);
		}
	}
}
