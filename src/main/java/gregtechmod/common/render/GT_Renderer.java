package gregtechmod.common.render;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_Utility;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GT_Renderer extends RenderPlayer {
	
	public GT_Renderer() {
		super(net.minecraft.client.Minecraft.getMinecraft().getRenderManager());
		MinecraftForge.EVENT_BUS.register(this);
	}
	
	@SubscribeEvent
	public void receiveRenderEvent(RenderPlayerEvent.Pre aEvent) {
		if (GT_Utility.getFullInvisibility(aEvent.getEntityPlayer())) {aEvent.setCanceled(true); return;}
	}
	
	@SubscribeEvent
	public void receiveRenderSpecialsEvent(RenderPlayerEvent.Specials.Pre aEvent) {
		AbstractClientPlayer aPlayer = (AbstractClientPlayer)aEvent.getEntityPlayer();
		float aPartialTicks = aEvent.getPartialRenderTick();
		
		if (GT_Utility.getFullInvisibility(aPlayer)) {aEvent.setCanceled(true); return;}
		
		if (aPlayer.isInvisible()) return;
        if (GT_Utility.getPotion(aPlayer, Integer.valueOf(net.minecraft.potion.Potion.getIdFromPotion(net.minecraft.init.MobEffects.INVISIBILITY)))) return;
        
        try {
            ResourceLocation tResource = null;
            
            String playerName = aPlayer.getName();
		    for (String entry : GT_Mod.mBrainTechCapeList) {
		        if (entry.equalsIgnoreCase(playerName)) {
		            tResource = new ResourceLocation(GregTech_API.MOD_ID, "textures/BrainTechCape.png");
		            break;
		        }
		    }
	    	for (String entry : GT_Mod.mGregTechCapeList) {
	    	    if (entry.equalsIgnoreCase(playerName)) {
	    	        tResource = new ResourceLocation(GregTech_API.MOD_ID, "textures/GregTechCape.png");
	    	        break;
	    	    }
	    	}
    		if (aPlayer.getName().equalsIgnoreCase("Mr_Brain"))
    			tResource = new ResourceLocation(GregTech_API.MOD_ID, "textures/MrBrainCape.png");
    		if (aPlayer.getName().equalsIgnoreCase("GregoriusT"))
    			tResource = new ResourceLocation(GregTech_API.MOD_ID, "textures/GregoriusCape.png");
    		if (aPlayer.getName().equalsIgnoreCase("The_DnK"))
    			tResource = new ResourceLocation(GregTech_API.MOD_ID, "textures/GregTechCape.png");
    		
    		
	        if (tResource != null && aPlayer.isWearing(net.minecraft.entity.player.EnumPlayerModelParts.CAPE)) {
	        	bindTexture(tResource);
	            GL11.glPushMatrix();
	            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
	            double d0 = aPlayer.chasingPosX - (aPlayer.prevPosX + (aPlayer.posX - aPlayer.prevPosX) * (double)aPartialTicks);
	            double d1 = aPlayer.chasingPosY - (aPlayer.prevPosY + (aPlayer.posY - aPlayer.prevPosY) * (double)aPartialTicks);
	            double d2 = aPlayer.chasingPosZ - (aPlayer.prevPosZ + (aPlayer.posZ - aPlayer.prevPosZ) * (double)aPartialTicks);
	            float f6 = aPlayer.prevRenderYawOffset + (aPlayer.renderYawOffset - aPlayer.prevRenderYawOffset) * aPartialTicks;
	            double d3 = (double)MathHelper.sin(f6 * (float)Math.PI / 180.0F);
	            double d4 = (double)(-MathHelper.cos(f6 * (float)Math.PI / 180.0F));
	            float f7 = (float)d1 * 10.0F;
	            float f8 = (float)(d0 * d3 + d2 * d4) * 100.0F;
	            float f9 = (float)(d0 * d4 - d2 * d3) * 100.0F;
	            if (f7 < -6.0F) f7 = -6.0F;
	            if (f7 > 32.0F) f7 = 32.0F;
	            if (f8 <  0.0F) f8 =  0.0F;
	            float f10 = aPlayer.prevCameraYaw + (aPlayer.cameraYaw - aPlayer.prevCameraYaw) * aPartialTicks;
	            f7 += MathHelper.sin((aPlayer.prevDistanceWalkedModified + (aPlayer.distanceWalkedModified - aPlayer.prevDistanceWalkedModified) * aPartialTicks) * 6.0F) * 32.0F * f10;
	            if (aPlayer.isSneaking()) {
	                f7 += 25.0F;
	            }
	            GL11.glRotatef(6.0F + f8 / 2.0F + f7, 1.0F, 0.0F, 0.0F);
	            GL11.glRotatef(f9 / 2.0F, 0.0F, 0.0F, 1.0F);
	            GL11.glRotatef(-f9 / 2.0F, 0.0F, 1.0F, 0.0F);
	            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
				((net.minecraft.client.model.ModelPlayer)mainModel).renderCape(0.0625F);
	            GL11.glPopMatrix();
	        }
	    } catch (Throwable e) {
	    	if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);
	    }
	}
}