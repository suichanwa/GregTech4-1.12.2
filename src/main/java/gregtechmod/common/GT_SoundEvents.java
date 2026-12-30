package gregtechmod.common;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Registers GregTech 4 SoundEvents so playNamedSound resolves them on 1.12.2.
 */
@Mod.EventBusSubscriber(modid = GT_Mod.MODID)
public final class GT_SoundEvents {
	private GT_SoundEvents() {}

	@SubscribeEvent
	public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
		Set<ResourceLocation> seen = new LinkedHashSet<ResourceLocation>();
		for (String name : GregTech_API.sSoundList.values()) {
			if (name == null || !name.startsWith(GregTech_API.MOD_ID + ":")) {
				continue;
			}
			ResourceLocation id = new ResourceLocation(name.toLowerCase(Locale.ROOT));
			if (seen.add(id) && !event.getRegistry().containsKey(id)) {
				event.getRegistry().register(new SoundEvent(id).setRegistryName(id));
			}
		}
	}
}
