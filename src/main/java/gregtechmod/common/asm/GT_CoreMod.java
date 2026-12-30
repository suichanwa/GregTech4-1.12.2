package gregtechmod.common.asm;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

/**
 * @author TheDarkDnKTv
 *
 */
@IFMLLoadingPlugin.Name(GT_CoreMod.NAME)
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions({"gregtechmod.common.asm."})
@IFMLLoadingPlugin.SortingIndex(1001)
public class GT_CoreMod implements IFMLLoadingPlugin {
	
	public static final String NAME = "GregTech-Core";
	public static final Logger log;
	
	@Override
	public String[] getASMTransformerClass() {
		// 1.12.2: anvil repair is AnvilUpdateEvent and the reactor insert check is
		// IReactorComponent.canBePlacedIn. Only the max source tier has no public API.
		// The 1.7 transformers target IC2 2.2 class shapes and stay unloaded.
		return new String[] {
				"gregtechmod.common.asm.GT_MaxSourceTierTransformer",
				"gregtechmod.common.asm.GT_JeiAdvancedHandlerTransformer",
				"gregtechmod.common.asm.GT_JeiRecipeFocusTransformer"
		};
	}

	@Override
	public String getModContainerClass() {
		return null;
	}

	@Override
	public String getSetupClass() {
		return null;
	}

	@Override
	public void injectData(Map<String, Object> data) {}

	@Override
	public String getAccessTransformerClass() {
		return null;
	}
	
	static String getIC2CoreClass(String clz) {
		return "ic2.core." + clz;
	}
	
	static String getIC2APIClass(String clz) {
		return "ic2.api." + clz;
	}
	
	static String formatName(String name) {
		return name.replace('.', '/');
	}
	
	static {
		log	= LogManager.getLogger(NAME); 
	}
}
