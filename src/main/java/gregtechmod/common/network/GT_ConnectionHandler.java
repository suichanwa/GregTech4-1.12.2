package gregtechmod.common.network;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ConfigCategories;
import gregtechmod.api.util.GT_Log;
import gregtechmod.common.GT_GUIHandler;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.common.ForgeHooks;

import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ServerConnectionFromClientEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

public class GT_ConnectionHandler implements Runnable {
	
	@Override
	public void run() {
		FMLCommonHandler.instance().bus().register(this);
	}
	
	@SubscribeEvent
	public void playerLoggedIn(ServerConnectionFromClientEvent event) {
		NetHandlerPlayServer handler = (NetHandlerPlayServer) event.getHandler();
		EntityPlayerMP aPlayer = handler.player;
		if (aPlayer == null) return; 
		String aUserName = aPlayer.getName();
		if (!GT_Mod.mAlreadyPlayed || aUserName.equalsIgnoreCase("richardg867")) {
			handler.sendPacket(new SPacketChat(new TextComponentTranslation("gregtechmod.log_in.text_1")));
			handler.sendPacket(new SPacketChat(new TextComponentTranslation("gregtechmod.log_in.text_2")));
			ITextComponent comp = ForgeHooks.newChatWithLinks("https://github.com/Nukepowered/GregTech4");
			comp.getStyle().setColor(TextFormatting.YELLOW);
			handler.sendPacket(new SPacketChat(new TextComponentString("Github page: ").appendSibling(comp)));
			handler.sendPacket(new SPacketChat(new TextComponentString("~ Gregorius Techneticies, TheDarkDnKTv")));
			
			if (aUserName.equalsIgnoreCase("richardg867")) {
				handler.sendPacket(new SPacketChat(new TextComponentString("Is that enough of a disclaimer for you RichardG?")));
			}
			
			GT_Mod.mAlreadyPlayed = true;
		}
		if (GT_Mod.sMessage != null && GT_Mod.sMessage.length() > 5 && GregTech_API.sSpecialFile.get(GT_ConfigCategories.news, GT_Mod.sMessage, true)) {
			handler.sendPacket(new SPacketChat(new TextComponentString(GT_Mod.sMessage)));
		}

		try {
			int e = Integer.parseInt(((String) Class.forName("ic2.core.IC2").getField("VERSION").get((Object) null)).substring(4, 7));
			if (GregTech_API.DEBUG_MODE) {
				GT_Log.log.info("Industrialcraft Version: " + e);
			}

			if (e < 820) {
				handler.sendPacket(new SPacketChat(new TextComponentString("GregTech: Please update your IndustrialCraft here:")));
				handler.sendPacket(new SPacketChat(new TextComponentString("http://ic2api.player.to:8080/job/IC2_experimental/?")));
			}
		} catch (Throwable e) {
			handler.sendPacket(new SPacketChat(new TextComponentString("GregTech: Please update your IndustrialCraft here:")));
			handler.sendPacket(new SPacketChat(new TextComponentString("http://ic2api.player.to:8080/job/IC2_experimental/?")));
		}
	}
}