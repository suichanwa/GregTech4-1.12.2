package gregtechmod.integration.nei;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import gregtechmod.api.util.GT_Log;
import mezz.jei.Internal;
import mezz.jei.api.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Client proof for the NEI recipe page. Set {@code GT4_PHASE8_NEI=true}.
 * Opens a throwaway world named {@code phase8nei}, opens the inventory so
 * NEI calls the restored JEI method, then shows the centrifuge category and
 * saves a screenshot.
 */
@Mod.EventBusSubscriber(modid = "gregtech_addon", value = Side.CLIENT)
public final class GT_Phase8NeiProof {
	private static final boolean ARMED = "true".equalsIgnoreCase(System.getenv("GT4_PHASE8_NEI"));
	private static int step;
	private static int wait;

	private GT_Phase8NeiProof() {}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (!ARMED || event.phase != TickEvent.Phase.END || step >= 5) return;
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null) return;
		if (step == 0) {
			if (!(mc.currentScreen instanceof GuiMainMenu)) return;
			// A brand-new folder has no WorldInfo. Null settings then NPE inside launchIntegratedServer.
			WorldSettings settings = mc.getSaveLoader().canLoadWorld("phase8nei")
					? null
					: new WorldSettings(1L, GameType.CREATIVE, false, false, WorldType.DEFAULT);
			mc.launchIntegratedServer("phase8nei", "phase8nei", settings);
			step = 1;
			return;
		}
		if (step == 1) {
			if (mc.player == null || mc.world == null) return;
			mc.displayGuiScreen(new GuiInventory(mc.player));
			step = 2;
			return;
		}
		if (step == 2) {
			IJeiRuntime runtime = Internal.getRuntime();
			if (runtime == null || !(mc.currentScreen instanceof GuiContainer)) return;
			int size = -1;
			try {
				Method method = runtime.getClass().getMethod("getActiveAdvancedGuiHandlers", GuiContainer.class);
				Object result = method.invoke(runtime, mc.currentScreen);
				size = result instanceof List ? ((List<?>) result).size() : -1;
			} catch (Throwable t) {
				GT_Log.log.error("GT4 phase8 nei advancedHandlers failed", t);
			}
			GT_Log.log.info("GT4 phase8 nei advancedHandlers size={}", Integer.valueOf(size));
			runtime.getRecipesGui().showCategories(Collections.singletonList("gregtech_addon.centrifuge"));
			step = 3;
			return;
		}
		if (step == 3) {
			if (mc.currentScreen == null || !mc.currentScreen.getClass().getName().endsWith("RecipesGui")) return;
			wait++;
			if (wait < 30) return;
			ScreenShotHelper.saveScreenshot(mc.mcDataDir, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
			step = 4;
			wait = 0;
			return;
		}
		wait++;
		if (wait < 20) return;
		File dir = new File(mc.mcDataDir, "screenshots");
		File newest = newestPng(dir);
		GT_Log.log.info("GT4 phase8 nei category on screen uid=gregtech_addon.centrifuge file={}",
				newest == null ? "missing" : newest.getName());
		step = 5;
		mc.shutdown();
	}

	private static File newestPng(File dir) {
		File[] files = dir.listFiles();
		if (files == null) return null;
		File newest = null;
		for (int i = 0; i < files.length; i++) {
			File file = files[i];
			if (!file.getName().endsWith(".png")) continue;
			if (newest == null || file.lastModified() > newest.lastModified()) newest = file;
		}
		return newest;
	}
}
