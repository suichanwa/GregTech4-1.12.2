package gregtechmod.integration.nei;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import gregtechmod.api.util.GT_Log;
import net.minecraft.client.gui.inventory.GuiContainer;

/**
 * JEI 4.16.1 moved {@code JeiRuntime.getActiveAdvancedGuiHandlers} onto
 * {@code GuiScreenHelper} and made it private. NEI 2.4.3.245 still calls the
 * old method while laying out an inventory. The call is restored by
 * {@code GT_JeiAdvancedHandlerTransformer}.
 */
public final class GT_JeiRuntimeCompat {
	private static Field guiEventHandler;
	private static Field guiScreenHelper;
	private static Field advancedGuiHandlers;
	private static Method getGuiContainerClass;
	private static boolean broken;

	private GT_JeiRuntimeCompat() {}

	public static List<?> active(GuiContainer gui) {
		if (gui == null || broken) return Collections.emptyList();
		try {
			bind();
			Object handler = guiEventHandler.get(null);
			if (handler == null) return Collections.emptyList();
			Object helper = guiScreenHelper.get(handler);
			if (helper == null) return Collections.emptyList();
			List<?> all = (List<?>) advancedGuiHandlers.get(helper);
			List<Object> match = new ArrayList<Object>();
			if (all == null) return match;
			for (int i = 0; i < all.size(); i++) {
				Object advanced = all.get(i);
				if (advanced == null) continue;
				Class<?> guiClass = (Class<?>) getGuiContainerClass.invoke(advanced);
				if (guiClass != null && guiClass.isInstance(gui)) match.add(advanced);
			}
			return match;
		} catch (Throwable t) {
			broken = true;
			GT_Log.log.warn("GT4 phase8 nei advanced handler bridge failed", t);
			return Collections.emptyList();
		}
	}

	private static void bind() throws Exception {
		if (guiEventHandler != null) return;
		Class<?> internal = Class.forName("mezz.jei.Internal");
		guiEventHandler = internal.getDeclaredField("guiEventHandler");
		guiEventHandler.setAccessible(true);
		guiScreenHelper = Class.forName("mezz.jei.gui.GuiEventHandler").getDeclaredField("guiScreenHelper");
		guiScreenHelper.setAccessible(true);
		advancedGuiHandlers = Class.forName("mezz.jei.gui.GuiScreenHelper").getDeclaredField("advancedGuiHandlers");
		advancedGuiHandlers.setAccessible(true);
		getGuiContainerClass = Class.forName("mezz.jei.api.gui.IAdvancedGuiHandler").getMethod("getGuiContainerClass");
	}
}
