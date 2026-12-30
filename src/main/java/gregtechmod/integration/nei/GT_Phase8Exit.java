package gregtechmod.integration.nei;

import gregtechmod.api.util.GT_Log;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Closes the client at the main menu. Armed only when {@code GT4_PHASE8_EXIT=true}.
 * Does not open a world. Used by phase 8 boots after CraftTweaker.
 */
@Mod.EventBusSubscriber(modid = "gregtech_addon", value = Side.CLIENT)
public final class GT_Phase8Exit {
	private static final boolean ARMED = "true".equalsIgnoreCase(System.getenv("GT4_PHASE8_EXIT"));
	private static boolean done;

	private GT_Phase8Exit() {}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (!ARMED || done || event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getMinecraft();
		if (!(mc.currentScreen instanceof GuiMainMenu)) return;
		done = true;
		GT_Log.log.info("GT4 phase8 exit menu");
		mc.shutdown();
	}
}
