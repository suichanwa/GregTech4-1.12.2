package gregtechmod.integration.nei;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.recipe.ChancedOutput;
import gregtechmod.api.recipe.Ingredient;
import gregtechmod.api.recipe.Recipe;
import gregtechmod.api.util.GT_Log;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_AlloySmelter;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Assembler;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Bender;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Canner;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Compressor;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Cutter;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_E_Furnace;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Extractor;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Extruder;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Hammer;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Lathe;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Macerator;
import gregtechmod.common.gui.GT_GUIContainer_BasicMachine_Wiremill;
import gregtechmod.common.gui.GT_GUIContainer_Scrapboxinator;
import gregtechmod.common.gui.GT_GUIContainer_BlastFurnace;
import gregtechmod.common.gui.GT_GUIContainer_BronzeBlastFurnace;
import gregtechmod.common.gui.GT_GUIContainer_Centrifuge;
import gregtechmod.common.gui.GT_GUIContainer_ChemicalReactor;
import gregtechmod.common.gui.GT_GUIContainer_DistillationTower;
import gregtechmod.common.gui.GT_GUIContainer_Electrolyzer;
import gregtechmod.common.gui.GT_GUIContainer_FusionComputer;
import gregtechmod.common.gui.GT_GUIContainer_Grinder;
import gregtechmod.common.gui.GT_GUIContainer_ImplosionCompressor;
import gregtechmod.common.gui.GT_GUIContainer_Sawmill;
import gregtechmod.common.gui.GT_GUIContainer_VacuumFreezer;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.ISubtypeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableAnimated;
import mezz.jei.api.gui.IDrawableStatic;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.ITooltipCallback;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;

/**
 * Ports every GT4 NEI recipe page onto JEI using the authentic GT4
 * {@code textures/gui/nei*.png} backgrounds, animated progress arrows,
 * real machine catalysts, fluid slots, chanced-output tooltips, and EU/time info.
 */
@JEIPlugin
public class GT_JEIPlugin implements IModPlugin {
	private static final Map<String, Layout> LAYOUTS = buildLayouts();
	private static mezz.jei.api.ingredients.IIngredientBlacklist sBlacklist;

	private static boolean active() {
		return FMLCommonHandler.instance().getSide().isClient() && (Loader.isModLoaded("jei") || Loader.isModLoaded("nei"));
	}

	private static void addCatalysts(IModRegistry registry, String uid, int... ids) {
		for (int id : ids) {
			GT_MachineRecipeFocus.bind(id, uid);
			ItemStack cat = machineStack(id);
			if (!cat.isEmpty()) registry.addRecipeCatalyst(cat, uid);
		}
	}

	private static ItemStack machineStack(int id) {
		if (GregTech_API.mMetaTileList != null && id >= 0 && id < GregTech_API.mMetaTileList.length && GregTech_API.mMetaTileList[id] != null) {
			return GregTech_API.mMetaTileList[id].getStackForm(1);
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime runtime) {
		if (runtime == null) return;
		GT_MachineRecipeFocus.setRegistry(runtime.getRecipeRegistry());
		if (GregTech_API.sHideZeroUseMetaItems) {
			hideZeroUseMetaItems(runtime);
		}
	}

	private static void hideZeroUseMetaItems(IJeiRuntime runtime) {
		try {
			mezz.jei.api.IRecipeRegistry recipes = runtime.getRecipeRegistry();
			mezz.jei.api.ingredients.IIngredientBlacklist blacklist = sBlacklist;
			if (blacklist == null) return;
			Item metaItem = Item.getByNameOrId("gregtech_addon:metaitem_1");
			if (metaItem == null) return;
			net.minecraft.util.NonNullList<ItemStack> stacks = net.minecraft.util.NonNullList.create();
			metaItem.getSubItems(GregTech_API.TAB_GREGTECH, stacks);
			int hidden = 0;
			for (ItemStack stack : stacks) {
				if (stack.isEmpty()) continue;
				boolean used = !recipes.getRecipeCategories(recipes.createFocus(mezz.jei.api.recipe.IFocus.Mode.INPUT, stack)).isEmpty();
				if (!used) {
					used = !recipes.getRecipeCategories(recipes.createFocus(mezz.jei.api.recipe.IFocus.Mode.OUTPUT, stack)).isEmpty();
				}
				if (!used) {
					blacklist.addIngredientToBlacklist(stack);
					hidden++;
				}
			}
			GT_Log.log.info("GT4 JEI hid {} zero-use metaitem_1 entries", Integer.valueOf(hidden));
		} catch (Throwable e) {
			GT_Log.log.error("GT4 JEI hide_zero_use_metaitems failed", e);
		}
	}

	@Override
	public void registerItemSubtypes(ISubtypeRegistry subtypeRegistry) {
		if (GregTech_API.sBlockList == null || GregTech_API.sBlockList.length < 2 || GregTech_API.sBlockList[1] == null) return;
		Item machine = Item.getItemFromBlock(GregTech_API.sBlockList[1]);
		if (machine == null) return;
		// One item, many metas. Without this, JEI treats every machine as the same ingredient.
		subtypeRegistry.registerSubtypeInterpreter(machine, new ISubtypeRegistry.ISubtypeInterpreter() {
			@Override
			public String apply(ItemStack stack) {
				return Integer.toString(stack.getItemDamage());
			}
		});
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		if (!active()) return;
		IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
		GT_RecipeHandler[] handlers = GT_RecipeHandler.all();
		List<IRecipeCategory<GTRecipe>> categories = new ArrayList<IRecipeCategory<GTRecipe>>();
		for (int i = 0; i < handlers.length; i++) {
			GT_RecipeHandler handler = handlers[i];
			Layout layout = LAYOUTS.get(handler.name);
			categories.add(new Category(handler, layout, gui));
		}
		registration.addRecipeCategories(categories.toArray(new IRecipeCategory[categories.size()]));
		GT_MultiblockJEI.registerCategories(registration);
		GT_OreGenJEI.registerCategories(registration);
	}

	@Override
	public void register(IModRegistry registry) {
		if (!active()) return;
		sBlacklist = registry.getJeiHelpers().getIngredientBlacklist();
		GT_RecipeHandler[] handlers = GT_RecipeHandler.all();
		int recipes = 0;
		for (int i = 0; i < handlers.length; i++) {
			GT_RecipeHandler handler = handlers[i];
			String uid = "gregtech_addon." + handler.name;
			registry.handleRecipes(Recipe.class, new WrapperFactory(handler.name), uid);
			List<Recipe> list = handler.map.getRecipes();
			registry.addRecipes(list, uid);
			recipes += list.size();
			Layout layout = LAYOUTS.get(handler.name);
			if (layout != null) {
				for (int id : layout.catalystIds) {
					GT_MachineRecipeFocus.bind(id, uid);
					ItemStack cat = machineStack(id);
					if (!cat.isEmpty()) registry.addRecipeCatalyst(cat, uid);
				}
			}
		}

		// 4.16.44 bound these GUIs to vanilla smelting and the IC2 pages. IC2 2.8
		// category uids are the TeBlock names (macerator, extractor, compressor).
		addCatalysts(registry, VanillaRecipeCategoryUid.SMELTING, 54, 63, 131, 138);
		addCatalysts(registry, "macerator", 50, 130);
		addCatalysts(registry, "extractor", 51, 135);
		addCatalysts(registry, "compressor", 52, 134);
		addCatalysts(registry, VanillaRecipeCategoryUid.CRAFTING, 128);
		registry.getRecipeTransferRegistry().addRecipeTransferHandler(
			gregtechmod.common.containers.GT_Container_BronzeWorkbench.class,
			VanillaRecipeCategoryUid.CRAFTING, 21, 9, 36, 36);
		registry.getRecipeTransferRegistry().addRecipeTransferHandler(
			gregtechmod.common.containers.GT_Container_AdvancedWorkbench.class,
			VanillaRecipeCategoryUid.CRAFTING, 21, 9, 36, 36);

		// Recipe click areas matching every GT4 machine GUI progress bar.
		registry.addRecipeClickArea(GT_GUIContainer_Centrifuge.class, 83, 23, 10, 10, "gregtech_addon.centrifuge"); // up arrow
		registry.addRecipeClickArea(GT_GUIContainer_Centrifuge.class, 68, 38, 10, 10, "gregtech_addon.centrifuge"); // left arrow
		registry.addRecipeClickArea(GT_GUIContainer_Centrifuge.class, 83, 53, 10, 10, "gregtech_addon.centrifuge"); // down arrow
		registry.addRecipeClickArea(GT_GUIContainer_Centrifuge.class, 98, 38, 10, 10, "gregtech_addon.centrifuge"); // right arrow
		registry.addRecipeClickArea(GT_GUIContainer_Electrolyzer.class, 73, 34, 30, 10, "gregtech_addon.electrolyzer");
		registry.addRecipeClickArea(GT_GUIContainer_ChemicalReactor.class, 73, 34, 30, 10, "gregtech_addon.chemical");
		registry.addRecipeClickArea(GT_GUIContainer_VacuumFreezer.class, 58, 28, 20, 11, "gregtech_addon.vacuum_freezer");
		registry.addRecipeClickArea(GT_GUIContainer_Grinder.class, 58, 28, 20, 11, "gregtech_addon.grinder");
		registry.addRecipeClickArea(GT_GUIContainer_BlastFurnace.class, 58, 28, 20, 11, "gregtech_addon.blast");
		registry.addRecipeClickArea(GT_GUIContainer_BronzeBlastFurnace.class, 58, 28, 20, 11, "gregtech_addon.bronze_blast");
		registry.addRecipeClickArea(GT_GUIContainer_Sawmill.class, 58, 28, 20, 11, "gregtech_addon.sawmill");
		registry.addRecipeClickArea(GT_GUIContainer_ImplosionCompressor.class, 58, 28, 20, 11, "gregtech_addon.implosion");
		registry.addRecipeClickArea(GT_GUIContainer_FusionComputer.class, 72, 35, 22, 15, "gregtech_addon.fusion");
		registry.addRecipeClickArea(GT_GUIContainer_DistillationTower.class, 80, 4, 16, 72, "gregtech_addon.distillation");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Wiremill.class, 78, 24, 20, 18, "gregtech_addon.wiremill");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_AlloySmelter.class, 78, 24, 20, 18, "gregtech_addon.alloy");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_E_Furnace.class, 78, 24, 20, 18, VanillaRecipeCategoryUid.SMELTING);
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Macerator.class, 78, 24, 20, 18, "macerator");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Extractor.class, 78, 24, 20, 18, "extractor");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Compressor.class, 78, 24, 20, 18, "compressor");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Hammer.class, 78, 24, 20, 18, "gregtech_addon.hammer");
		registry.addRecipeClickArea(GT_GUIContainer_Scrapboxinator.class, 56, 51, 18, 18, "ic2.scrapbox");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Canner.class, 78, 24, 20, 18, "gregtech_addon.canner");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Bender.class, 78, 24, 20, 18, "gregtech_addon.bender");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Assembler.class, 78, 24, 20, 18, "gregtech_addon.assembler");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Lathe.class, 78, 24, 20, 18, "gregtech_addon.lathe");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Cutter.class, 78, 24, 20, 18, "gregtech_addon.cutter");
		registry.addRecipeClickArea(GT_GUIContainer_BasicMachine_Extruder.class, 78, 24, 20, 18, "gregtech_addon.extruder");

		GT_MultiblockJEI.register(registry);
		GT_OreGenJEI.register(registry);
		GT_Log.log.info("GT4 phase8 nei recipes maps={} recipes={} handler={}", Integer.valueOf(handlers.length), Integer.valueOf(recipes), handlers[0].getClass().getSimpleName());
	}

	private static final class SlotPos {
		final int x, y;
		final int w, h;
		SlotPos(int x, int y) { this(x, y, 16, 16); }
		SlotPos(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
	}

	private static final class ArrowDef {
		final int u, v, w, h, dx, dy;
		final IDrawableAnimated.StartDirection dir;
		ArrowDef(int u, int v, int w, int h, int dx, int dy, IDrawableAnimated.StartDirection dir) {
			this.u = u; this.v = v; this.w = w; this.h = h; this.dx = dx; this.dy = dy; this.dir = dir;
		}
	}

	private static final class Layout {
		final ResourceLocation texture;
		final int bgU, bgV, bgW, bgH;
		final int infoY;
		final int[] catalystIds;
		final SlotPos[] inputs;
		final SlotPos[] outputs;
		final SlotPos[] fluidInputs;
		final SlotPos[] fluidOutputs;
		final ArrowDef[] arrows;
		final boolean isFuel;
		final boolean isFusion;
		final boolean isBlast;
		final boolean isBronzeBlast;

		Layout(String tex, int bgU, int bgV, int bgW, int bgH, int infoY, int[] catalystIds,
				SlotPos[] inputs, SlotPos[] outputs, SlotPos[] fluidInputs, SlotPos[] fluidOutputs,
				ArrowDef[] arrows, boolean isFuel, boolean isFusion, boolean isBlast, boolean isBronzeBlast) {
			this.texture = new ResourceLocation("gregtech_addon", "textures/gui/" + tex);
			this.bgU = bgU; this.bgV = bgV; this.bgW = bgW; this.bgH = bgH;
			this.infoY = infoY;
			this.catalystIds = catalystIds;
			this.inputs = inputs;
			this.outputs = outputs;
			this.fluidInputs = fluidInputs;
			this.fluidOutputs = fluidOutputs;
			this.arrows = arrows;
			this.isFuel = isFuel;
			this.isFusion = isFusion;
			this.isBlast = isBlast;
			this.isBronzeBlast = isBronzeBlast;
		}
	}

	private static SlotPos s(int x, int y) { return new SlotPos(x, y); }

	private static Map<String, Layout> buildLayouts() {
		Map<String, Layout> m = new HashMap<String, Layout>();

		// Industrial Centrifuge: center input (79,41), cell input (49,11), 4 outputs (79,11), (109,41), (79,71), (49,41), fluid out (109,72)
		m.put("centrifuge", new Layout("neicentrifuge.png", 5, 5, 166, 124, 93,
			new int[] { 62 },
			new SlotPos[] { s(79, 41), s(49, 11) },
			new SlotPos[] { s(79, 11), s(109, 41), s(79, 71), s(49, 41) },
			new SlotPos[] { s(79, 41) },
			new SlotPos[] { s(109, 72) },
			new ArrowDef[] {
				new ArrowDef(193, 36, 10, 10, 83, 30, IDrawableAnimated.StartDirection.BOTTOM),
				new ArrowDef(193, 66, 10, 10, 83, 60, IDrawableAnimated.StartDirection.TOP),
				new ArrowDef(178, 51, 10, 10, 68, 45, IDrawableAnimated.StartDirection.RIGHT),
				new ArrowDef(208, 51, 10, 10, 98, 45, IDrawableAnimated.StartDirection.LEFT)
			}, false, false, false, false));

		// Industrial Electrolyzer: input (79,45), cell (49,45), 4 outputs (49,15),(69,15),(89,15),(109,15), fluid out (109,46)
		m.put("electrolyzer", new Layout("neielectrolyzer.png", 5, 5, 166, 98, 66,
			new int[] { 25 },
			new SlotPos[] { s(79, 45), s(49, 45) },
			new SlotPos[] { s(49, 15), s(69, 15), s(89, 15), s(109, 15) },
			new SlotPos[] { s(79, 45) },
			new SlotPos[] { s(109, 46) },
			new ArrowDef[] { new ArrowDef(183, 34, 30, 10, 73, 34, IDrawableAnimated.StartDirection.BOTTOM) },
			false, false, false, false));

		// Chemical Reactor: 2 inputs (69,15), (89,15), output (79,45)
		m.put("chemical", new Layout("neichemicalreactor.png", 5, 5, 166, 98, 66,
			new int[] { 41 },
			new SlotPos[] { s(69, 15), s(89, 15) },
			new SlotPos[] { s(79, 45) },
			new SlotPos[] { s(69, 15), s(89, 15) },
			new SlotPos[] { s(79, 45) },
			new ArrowDef[] { new ArrowDef(183, 34, 30, 10, 73, 34, IDrawableAnimated.StartDirection.TOP) },
			false, false, false, false));

		// Vacuum Freezer: input (53,24), output (105,24)
		m.put("vacuum_freezer", new Layout("neivacuumfreezer.png", 5, 5, 166, 86, 52,
			new int[] { 38 },
			new SlotPos[] { s(53, 24) },
			new SlotPos[] { s(105, 24) },
			new SlotPos[] {}, new SlotPos[] {},
			new ArrowDef[] { new ArrowDef(176, 0, 20, 11, 78, 28, IDrawableAnimated.StartDirection.LEFT) },
			false, false, false, false));

		// Industrial Grinder: 2 inputs (33,15),(33,33), 4 outputs (85,24),(103,24),(121,24),(139,24)
		m.put("grinder", new Layout("neigrinder.png", 5, 5, 166, 90, 56,
			new int[] { 28 },
			new SlotPos[] { s(33, 15), s(33, 33) },
			new SlotPos[] { s(85, 24), s(103, 24), s(121, 24), s(139, 24) },
			new SlotPos[] { s(33, 33) },
			new SlotPos[] {},
			new ArrowDef[] {},
			false, false, false, false));

		// Industrial Blast Furnace: 2 inputs (33,15),(33,33), 2 outputs (85,24),(103,24)
		m.put("blast", new Layout("neiblast.png", 5, 5, 166, 96, 54,
			new int[] { 29 },
			new SlotPos[] { s(33, 15), s(33, 33) },
			new SlotPos[] { s(85, 24), s(103, 24) },
			new SlotPos[] {}, new SlotPos[] {},
			new ArrowDef[] { new ArrowDef(176, 0, 20, 11, 58, 28, IDrawableAnimated.StartDirection.LEFT) },
			false, false, true, false));

		// Bronze Blast Furnace: same layout, no EU/heat
		m.put("bronze_blast", new Layout("neiblast.png", 5, 5, 166, 74, 54,
			new int[] { 136 },
			new SlotPos[] { s(33, 15), s(33, 33) },
			new SlotPos[] { s(85, 24), s(103, 24) },
			new SlotPos[] {}, new SlotPos[] {},
			new ArrowDef[] { new ArrowDef(176, 0, 20, 11, 58, 28, IDrawableAnimated.StartDirection.LEFT) },
			false, false, false, true));

		// Industrial Sawmill: 2 inputs (33,15),(33,33), 3 outputs (85,24),(103,24),(121,24)
		m.put("sawmill", new Layout("neisawmill.png", 5, 5, 166, 90, 56,
			new int[] { 32 },
			new SlotPos[] { s(33, 15), s(33, 33) },
			new SlotPos[] { s(85, 24), s(103, 24), s(121, 24) },
			new SlotPos[] { s(33, 33) },
			new SlotPos[] {},
			new ArrowDef[] {},
			false, false, false, false));

		// Implosion Compressor: 2 inputs (33,15),(33,33), 2 outputs (85,24),(103,24)
		m.put("implosion", new Layout("neiimplosion.png", 5, 5, 166, 90, 56,
			new int[] { 31 },
			new SlotPos[] { s(33, 15), s(33, 33) },
			new SlotPos[] { s(85, 24), s(103, 24) },
			new SlotPos[] {}, new SlotPos[] {},
			new ArrowDef[] { new ArrowDef(176, 0, 20, 11, 58, 28, IDrawableAnimated.StartDirection.LEFT) },
			false, false, false, false));

		// Fusion Reactor: 2 inputs (47,16),(47,52), big output (103,30 26x26)
		m.put("fusion", new Layout("neifusionreactor.png", 5, 5, 166, 112, 74,
			new int[] { 80 },
			new SlotPos[] { s(47, 16), s(47, 52) },
			new SlotPos[] { new SlotPos(107, 34, 16, 16) },
			new SlotPos[] { s(47, 16), s(47, 52) },
			new SlotPos[] { new SlotPos(107, 34, 16, 16) },
			new ArrowDef[] { new ArrowDef(178, 14, 23, 15, 72, 35, IDrawableAnimated.StartDirection.LEFT) },
			false, true, false, false));

		// Distillation Tower: input (61,40), cell (61,58), 4 outputs (97,58),(97,40),(97,22),(97,4)
		m.put("distillation", new Layout("neidistillationtower.png", 5, 2, 166, 114, 80,
			new int[] { 44 },
			new SlotPos[] { s(61, 40), s(61, 58) },
			new SlotPos[] { s(97, 58), s(97, 40), s(97, 22), s(97, 4) },
			new SlotPos[] { s(61, 40) },
			new SlotPos[] { s(97, 58), s(97, 40), s(97, 22), s(97, 4) },
			new ArrowDef[] { new ArrowDef(176, 4, 16, 72, 80, 4, IDrawableAnimated.StartDirection.BOTTOM) },
			false, false, false, false));

		// Basic machines with 2 inputs + 1 output
		SlotPos[] in2 = new SlotPos[] { s(34, 24), s(52, 24) };
		SlotPos[] out1 = new SlotPos[] { s(106, 24) };
		SlotPos[] out2 = new SlotPos[] { s(106, 24), s(124, 24) };
		ArrowDef[] basicArrow = new ArrowDef[] { new ArrowDef(176, 0, 20, 18, 78, 24, IDrawableAnimated.StartDirection.LEFT) };

		m.put("alloy", new Layout("neialloysmelter.png", 5, 5, 166, 86, 52, new int[] { 56, 132 }, in2, out1, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("hammer", new Layout("neialloysmelter.png", 5, 5, 166, 86, 52, new int[] { 133 }, in2, out1, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("assembler", new Layout("neiassembler.png", 5, 5, 166, 86, 52, new int[] { 60 }, in2, out1, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("bender", new Layout("neibender.png", 5, 5, 166, 86, 52, new int[] { 59 }, in2, out1, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("extruder", new Layout("neiextruder.png", 5, 5, 166, 86, 52, new int[] { 115 }, in2, out1, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("canner", new Layout("neicanner.png", 5, 5, 166, 86, 52, new int[] { 57 }, in2, out2, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("lathe", new Layout("neilathe.png", 5, 5, 166, 86, 52, new int[] { 111 }, new SlotPos[] { s(52, 24) }, out2, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("cutter", new Layout("neicutter.png", 5, 5, 166, 86, 52, new int[] { 113 }, new SlotPos[] { s(52, 24) }, out1, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));
		m.put("wiremill", new Layout("neiwiremill.png", 5, 5, 166, 86, 52, new int[] { 55 }, new SlotPos[] { s(52, 24) }, out1, new SlotPos[0], new SlotPos[0], basicArrow, false, false, false, false));

		// Fuel generators (neifuel.png): input (60,34), empty cell out (79,34), fluid in (60,54)
		SlotPos[] fuelIn = new SlotPos[] { s(60, 34) };
		SlotPos[] fuelOut = new SlotPos[] { s(79, 34) };
		SlotPos[] fuelFluidIn = new SlotPos[] { s(60, 54) };
		SlotPos[] fuelFluidOut = new SlotPos[] { s(79, 54) };
		m.put("thermal_generator", new Layout("neifuel.png", 5, 18, 166, 84, 62, new int[] { 35 }, fuelIn, fuelOut, fuelFluidIn, fuelFluidOut, new ArrowDef[0], true, false, false, false));
		m.put("diesel_generator", new Layout("neifuel.png", 5, 18, 166, 84, 62, new int[] { 33 }, fuelIn, fuelOut, fuelFluidIn, new SlotPos[0], new ArrowDef[0], true, false, false, false));
		m.put("gas_turbine", new Layout("neifuel.png", 5, 18, 166, 84, 62, new int[] { 34 }, fuelIn, fuelOut, fuelFluidIn, new SlotPos[0], new ArrowDef[0], true, false, false, false));
		m.put("semifluid_generator", new Layout("neifuel.png", 5, 18, 166, 84, 62, new int[] { 36 }, fuelIn, fuelOut, fuelFluidIn, new SlotPos[0], new ArrowDef[0], true, false, false, false));
		m.put("plasma_generator", new Layout("neifuel.png", 5, 18, 166, 84, 62, new int[] { 37 }, fuelIn, fuelOut, fuelFluidIn, new SlotPos[0], new ArrowDef[0], true, false, false, false));
		m.put("magic_generator", new Layout("neifuel.png", 5, 18, 166, 84, 62, new int[] { 42 }, fuelIn, fuelOut, fuelFluidIn, new SlotPos[0], new ArrowDef[0], true, false, false, false));

		return m;
	}

	private static String fmt(long value) {
		return NumberFormat.getIntegerInstance(Locale.US).format(value);
	}

	private static String fmtTime(int ticks) {
		String s = String.format(Locale.US, "%.2f", ticks / 20.0D);
		if (s.endsWith(".00")) return s.substring(0, s.length() - 3);
		if (s.endsWith("0")) return s.substring(0, s.length() - 1);
		return s;
	}

	public static final class GTRecipe implements IRecipeWrapper {
		final Recipe recipe;
		final Layout layout;
		final Map<Integer, Integer> chanceBySlot = new HashMap<Integer, Integer>();

		GTRecipe(Recipe recipe, Layout layout) {
			this.recipe = recipe;
			this.layout = layout;
		}

		@Override
		public void getIngredients(IIngredients ingredients) {
			List<List<ItemStack>> items = new ArrayList<List<ItemStack>>();
			for (Ingredient input : recipe.getInputs()) items.add(copies(input.getVariants(), input.getCount()));
			ingredients.setInputLists(ItemStack.class, items);

			List<List<FluidStack>> fluids = new ArrayList<List<FluidStack>>();
			for (FluidStack fluid : recipe.getFluidInputs()) {
				List<FluidStack> one = new ArrayList<FluidStack>();
				if (fluid != null) one.add(fluid.copy());
				fluids.add(one);
			}
			ingredients.setInputLists(FluidStack.class, fluids);

			ingredients.setOutputs(ItemStack.class, outputs(recipe));

			List<FluidStack> fluidOut = new ArrayList<FluidStack>();
			for (FluidStack fluid : recipe.getFluidOutputs()) if (fluid != null) fluidOut.add(fluid.copy());
			ingredients.setOutputs(FluidStack.class, fluidOut);
		}

		@Override
		public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
			if (layout == null) return;
			FontRenderer font = minecraft.fontRenderer;
			int y = layout.infoY - layout.bgV;
			int eut = recipe.getEUt();
			int dur = recipe.getDuration();
			long total = (long) Math.abs(eut) * dur;
			String timeStr = fmtTime(dur);

			if (layout.isFuel) {
				long eu = total > 0 ? total : Math.abs(eut);
				font.drawString(I18n.format("nei.extras.eu_total", fmt(eu)), 6, y, 0xFF404040);
			} else if (layout.isFusion) {
				font.drawString(I18n.format("nei.fusion_reactor.info.1", fmt(recipe.getEUtoStart())), 6, y, 0xFF404040);
				if (eut >= 0) {
					font.drawString(I18n.format("nei.fusion_reactor.info.2", fmt(eut)) + "/t", 6, y + 10, 0xFF404040);
				} else {
					font.drawString(I18n.format("nei.fusion_reactor.info.3", fmt(-eut)) + "/t", 6, y + 10, 0xFF404040);
				}
				font.drawString(I18n.format("nei.extras.time", timeStr), 6, y + 20, 0xFF404040);
			} else if (layout.isBronzeBlast) {
				font.drawString(I18n.format("nei.extras.time", timeStr), 6, y, 0xFF404040);
			} else if (layout.isBlast) {
				Object temp = recipe.getMeta("minTemp");
				int offset = 0;
				if (temp != null) {
					font.drawString(I18n.format("nei.blast_furnance.info", fmt(((Number) temp).intValue())), 6, y, 0xFF404040);
					offset = 9;
				}
				font.drawString(I18n.format("nei.extras.eu_total", fmt(total)), 6, y + offset, 0xFF404040);
				font.drawString(I18n.format("nei.extras.time", timeStr), 6, y + offset + 9, 0xFF404040);
				font.drawString(I18n.format("nei.extras.eut", fmt(eut)), 6, y + offset + 18, 0xFF404040);
			} else {
				font.drawString(I18n.format("nei.extras.eu_total", fmt(total)), 6, y, 0xFF404040);
				font.drawString(I18n.format("nei.extras.time", timeStr), 6, y + 9, 0xFF404040);
				font.drawString(I18n.format("nei.extras.eut", fmt(eut)), 6, y + 18, 0xFF404040);
			}
		}
	}

	private static final class WrapperFactory implements mezz.jei.api.recipe.IRecipeWrapperFactory<Recipe> {
		private final Layout layout;
		WrapperFactory(String name) { this.layout = LAYOUTS.get(name); }

		@Override
		public IRecipeWrapper getRecipeWrapper(Recipe recipe) {
			return new GTRecipe(recipe, layout);
		}
	}

	private static final class Category implements IRecipeCategory<GTRecipe> {
		private final String uid;
		private final String title;
		private final Layout layout;
		private final IDrawable background;
		private final IDrawable icon;
		private final List<AnimatedPos> arrows = new ArrayList<AnimatedPos>();

		private static final class AnimatedPos {
			final IDrawableAnimated drawable;
			final int x, y;
			AnimatedPos(IDrawableAnimated drawable, int x, int y) {
				this.drawable = drawable; this.x = x; this.y = y;
			}
		}

		Category(GT_RecipeHandler handler, Layout layout, IGuiHelper gui) {
			this.uid = "gregtech_addon." + handler.name;
			this.title = I18n.format(handler.langKey);
			this.layout = layout;
			if (layout != null) {
				this.background = gui.createDrawable(layout.texture, layout.bgU, layout.bgV, layout.bgW, layout.bgH);
				ItemStack cat = layout.catalystIds.length > 0 ? machineStack(layout.catalystIds[0]) : ItemStack.EMPTY;
				this.icon = cat.isEmpty() ? null : gui.createDrawableIngredient(cat);
				for (ArrowDef a : layout.arrows) {
					IDrawableStatic stat = gui.createDrawable(layout.texture, a.u, a.v, a.w, a.h);
					arrows.add(new AnimatedPos(gui.createAnimatedDrawable(stat, 60, a.dir, false), a.dx - layout.bgU, a.dy - layout.bgV));
				}
			} else {
				this.background = gui.createBlankDrawable(166, 80);
				this.icon = null;
			}
		}

		@Override public String getUid() { return uid; }
		@Override public String getTitle() { return title; }
		@Override public String getModName() { return "GregTech"; }
		@Override public IDrawable getBackground() { return background; }
		@Override public IDrawable getIcon() { return icon; }

		@Override
		public void drawExtras(Minecraft minecraft) {
			for (int i = 0; i < arrows.size(); i++) {
				AnimatedPos a = arrows.get(i);
				a.drawable.draw(minecraft, a.x, a.y);
			}
		}

		@Override
		public void setRecipe(IRecipeLayout recipeLayout, final GTRecipe wrapper, IIngredients ingredients) {
			Recipe recipe = wrapper.recipe;
			IGuiItemStackGroup items = recipeLayout.getItemStacks();
			IGuiFluidStackGroup fluids = recipeLayout.getFluidStacks();
			wrapper.chanceBySlot.clear();
			int ox = layout != null ? layout.bgU : 0;
			int oy = layout != null ? layout.bgV : 0;
			int slot = 0;

			List<Ingredient> inputs = recipe.getInputs();
			for (int i = 0; i < inputs.size(); i++) {
				int x = (layout != null && i < layout.inputs.length) ? layout.inputs[i].x - ox : 4 + i * 18;
				int y = (layout != null && i < layout.inputs.length) ? layout.inputs[i].y - oy : 4;
				items.init(slot, true, x, y);
				items.set(slot, copies(inputs.get(i).getVariants(), inputs.get(i).getCount()));
				slot++;
			}

			List<ItemStack> direct = recipe.getOutputs();
			List<ChancedOutput> chanced = recipe.getChancedOutputs();
			int outIdx = 0;
			for (int i = 0; i < direct.size(); i++) {
				ItemStack stack = direct.get(i);
				if (stack == null || stack.isEmpty()) continue;
				int x = (layout != null && outIdx < layout.outputs.length) ? layout.outputs[outIdx].x - ox : 90 + (outIdx % 4) * 18;
				int y = (layout != null && outIdx < layout.outputs.length) ? layout.outputs[outIdx].y - oy : 4 + (outIdx / 4) * 18;
				items.init(slot, false, x, y);
				items.set(slot, stack.copy());
				slot++;
				outIdx++;
			}
			for (int i = 0; i < chanced.size(); i++) {
				ChancedOutput co = chanced.get(i);
				ItemStack stack = co.getStack();
				if (stack == null || stack.isEmpty()) continue;
				int x = (layout != null && outIdx < layout.outputs.length) ? layout.outputs[outIdx].x - ox : 90 + (outIdx % 4) * 18;
				int y = (layout != null && outIdx < layout.outputs.length) ? layout.outputs[outIdx].y - oy : 4 + (outIdx / 4) * 18;
				items.init(slot, false, x, y);
				items.set(slot, stack.copy());
				wrapper.chanceBySlot.put(Integer.valueOf(slot), Integer.valueOf(co.getChance()));
				slot++;
				outIdx++;
			}

			if (!wrapper.chanceBySlot.isEmpty()) {
				items.addTooltipCallback(new ITooltipCallback<ItemStack>() {
					@Override
					public void onTooltip(int slotIndex, boolean input, ItemStack ingredient, List<String> tooltip) {
						Integer chance = wrapper.chanceBySlot.get(Integer.valueOf(slotIndex));
						if (chance != null && chance.intValue() < 10000) {
							tooltip.add(TextFormatting.GOLD + String.format(Locale.US, "Chance: %.2f%%", chance.intValue() / 100.0D));
						}
					}
				});
			}

			int fSlot = 0;
			List<FluidStack> fluidIn = recipe.getFluidInputs();
			for (int i = 0; i < fluidIn.size(); i++) {
				FluidStack fs = fluidIn.get(i);
				if (fs == null) continue;
				// JEI GuiFluidStackGroup uses 0px padding, so offset +1,+1 inside the 18x18 slot border.
				int x = (layout != null && i < layout.fluidInputs.length) ? layout.fluidInputs[i].x + 1 - ox : 4 + i * 18;
				int y = (layout != null && i < layout.fluidInputs.length) ? layout.fluidInputs[i].y + 1 - oy : 44;
				int cap = Math.max(1000, fs.amount);
				fluids.init(fSlot, true, x, y, 16, 16, cap, false, null);
				fluids.set(fSlot, fs.copy());
				fSlot++;
			}

			List<FluidStack> fluidOut = recipe.getFluidOutputs();
			for (int i = 0; i < fluidOut.size(); i++) {
				FluidStack fs = fluidOut.get(i);
				if (fs == null) continue;
				int x = (layout != null && i < layout.fluidOutputs.length) ? layout.fluidOutputs[i].x + 1 - ox : 124 + i * 18;
				int y = (layout != null && i < layout.fluidOutputs.length) ? layout.fluidOutputs[i].y + 1 - oy : 44;
				int cap = Math.max(1000, fs.amount);
				fluids.init(fSlot, false, x, y, 16, 16, cap, false, null);
				fluids.set(fSlot, fs.copy());
				fSlot++;
			}
		}
	}

	private static List<ItemStack> copies(List<ItemStack> stacks, int count) {
		List<ItemStack> out = new ArrayList<ItemStack>();
		if (stacks == null) return out;
		for (int i = 0; i < stacks.size(); i++) {
			ItemStack stack = stacks.get(i);
			if (stack == null || stack.isEmpty()) continue;
			ItemStack copy = stack.copy();
			if (count > 0) copy.setCount(count);
			out.add(copy);
		}
		return out;
	}

	private static List<ItemStack> outputs(Recipe recipe) {
		List<ItemStack> out = new ArrayList<ItemStack>();
		List<ItemStack> direct = recipe.getOutputs();
		for (int i = 0; i < direct.size(); i++) {
			ItemStack stack = direct.get(i);
			if (stack != null && !stack.isEmpty()) out.add(stack.copy());
		}
		List<ChancedOutput> chanced = recipe.getChancedOutputs();
		for (int i = 0; i < chanced.size(); i++) {
			ItemStack stack = chanced.get(i).getStack();
			if (stack != null && !stack.isEmpty()) out.add(stack.copy());
		}
		return out;
	}
}
