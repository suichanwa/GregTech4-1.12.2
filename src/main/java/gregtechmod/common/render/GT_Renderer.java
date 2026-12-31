package gregtechmod.common.render;

import gregtechmod.api.util.GT_Utility;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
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
		if (GT_Utility.getFullInvisibility(aPlayer)) {aEvent.setCanceled(true);}
	}
}