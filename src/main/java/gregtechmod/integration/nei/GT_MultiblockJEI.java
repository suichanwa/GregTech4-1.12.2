package gregtechmod.integration.nei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import gregtechmod.api.GregTech_API;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

/**
 * JEI/HEI (and NEI) recipe category showing every GT4 multiblock structure,
 * an interactive layer-by-layer 3D preview, build notes, and exact block counts.
 */
public final class GT_MultiblockJEI {
	public static final String UID = "gregtech_addon.multiblocks";
	private static final int WIDTH = 156;
	private static final int HEIGHT = 148;
	private static final ResourceLocation TAB_ICON = new ResourceLocation("gregtech_addon", "textures/gui/multiblock_icon.png");

	private GT_MultiblockJEI() {}

	public static void registerCategories(IRecipeCategoryRegistration registration) {
		IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
		registration.addRecipeCategories(new Category(gui));
	}

	public static void register(IModRegistry registry) {
		List<MultiblockDef> defs = buildDefinitions();
		List<Wrapper> wrappers = new ArrayList<Wrapper>(defs.size());
		for (MultiblockDef def : defs) {
			wrappers.add(new Wrapper(def));
			ItemStack controller = def.controller();
			if (!controller.isEmpty()) {
				registry.addRecipeCatalyst(controller, UID);
			}
		}
		registry.addRecipes(wrappers, UID);
	}

	private static ItemStack blockStack(int listIndex, int meta, int count) {
		if (GregTech_API.sBlockList == null || listIndex >= GregTech_API.sBlockList.length) return ItemStack.EMPTY;
		Block b = GregTech_API.sBlockList[listIndex];
		if (b == null) return ItemStack.EMPTY;
		Item item = Item.getItemFromBlock(b);
		if (item == null || item == Items.AIR) return ItemStack.EMPTY;
		return new ItemStack(item, count, meta);
	}

	private static ItemStack machineStack(int meta, int count) {
		if (GregTech_API.mMetaTileList != null && meta >= 0 && meta < GregTech_API.mMetaTileList.length && GregTech_API.mMetaTileList[meta] != null) {
			return GregTech_API.mMetaTileList[meta].getStackForm(count);
		}
		return blockStack(1, meta, count);
	}

	private static final class BlockPosEntry {
		final int x, y, z;
		final ItemStack stack;
		BlockPosEntry(int x, int y, int z, ItemStack stack) {
			this.x = x; this.y = y; this.z = z; this.stack = stack;
		}
	}

	private static final class MultiblockDef {
		final String name;
		final int controllerId;
		final String note1;
		final String note2;
		final List<BlockPosEntry> blocks = new ArrayList<BlockPosEntry>();
		final List<ItemStack> bom = new ArrayList<ItemStack>();
		int minX, maxX, minY, maxY, minZ, maxZ;

		MultiblockDef(String name, int controllerId, String note1, String note2) {
			this.name = name;
			this.controllerId = controllerId;
			this.note1 = note1;
			this.note2 = note2;
		}

		ItemStack controller() {
			return machineStack(controllerId, 1);
		}

		void add(int x, int y, int z, ItemStack stack) {
			if (stack == null || stack.isEmpty()) return;
			blocks.add(new BlockPosEntry(x, y, z, stack));
		}

		void finalizeDef() {
			if (blocks.isEmpty()) return;
			minX = maxX = blocks.get(0).x;
			minY = maxY = blocks.get(0).y;
			minZ = maxZ = blocks.get(0).z;
			Map<String, ItemStack> counts = new LinkedHashMap<String, ItemStack>();
			for (BlockPosEntry e : blocks) {
				if (e.x < minX) minX = e.x;
				if (e.x > maxX) maxX = e.x;
				if (e.y < minY) minY = e.y;
				if (e.y > maxY) maxY = e.y;
				if (e.z < minZ) minZ = e.z;
				if (e.z > maxZ) maxZ = e.z;
				String key = e.stack.getItem().getRegistryName() + "@" + e.stack.getMetadata();
				ItemStack existing = counts.get(key);
				if (existing == null) {
					ItemStack copy = e.stack.copy();
					copy.setCount(1);
					counts.put(key, copy);
				} else {
					existing.grow(1);
				}
			}
			bom.addAll(counts.values());
			Collections.sort(blocks, new Comparator<BlockPosEntry>() {
				@Override
				public int compare(BlockPosEntry a, BlockPosEntry b) {
					int da = a.x + a.z;
					int db = b.x + b.z;
					if (da != db) return Integer.compare(da, db);
					if (a.y != b.y) return Integer.compare(a.y, b.y);
					return Integer.compare(a.x, b.x);
				}
			});
		}

		int layers() {
			return maxY - minY + 1;
		}
	}

	private static List<MultiblockDef> buildDefinitions() {
		List<MultiblockDef> out = new ArrayList<MultiblockDef>();
		ItemStack std = blockStack(0, 13, 1);       // Standard Machine Casing
		ItemStack reinf = blockStack(0, 14, 1);     // Reinforced Machine Casing
		ItemStack adv = blockStack(0, 15, 1);       // Advanced Machine Casing
		ItemStack fCoil = blockStack(0, 1, 1);      // Fusion Coil
		ItemStack bronzeBrick = blockStack(4, 13, 1); // Bronze Plated Bricks
		ItemStack water = new ItemStack(Items.WATER_BUCKET);
		ItemStack lava = new ItemStack(Items.LAVA_BUCKET);
		ItemStack fEnergy = machineStack(81, 1);
		ItemStack fInject = machineStack(82, 1);
		ItemStack fExtract = machineStack(83, 1);
		ItemStack hInput = machineStack(91, 1);
		ItemStack hOutput = machineStack(92, 1);
		ItemStack hMaint = machineStack(93, 1);
		ItemStack hDynamo = machineStack(94, 1);

		// 1. Bronze Blast Furnace (3x4x3, hollow 1x2 center, controller at front y=1)
		{
			MultiblockDef d = new MultiblockDef("Bronze Blast Furnace", 136,
				"3x4x3 Bronze Plated Bricks, hollow center", "Controller on front face (y=1)");
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 2; j++) for (int k = 0; k <= 2; k++) {
				if (i == 0 && j == 0 && k == 0) { d.add(i, j, k, machineStack(136, 1)); continue; }
				if (i == 0 && (j == 0 || j == 1) && k == 1) continue;
				d.add(i, j, k, bronzeBrick);
			}
			d.finalizeDef();
			out.add(d);
		}

		// 2. Industrial Blast Furnace (3x4x3 behind controller, any casings 13/14/15)
		{
			MultiblockDef d = new MultiblockDef("Industrial Blast Furnace", 29,
				"3x4x3 Standard/Reinforced/Adv. Casings", "Optional lava in center (+250K each)");
			for (int i = -1; i <= 1; i++) for (int j = 0; j <= 3; j++) for (int k = 1; k <= 3; k++) {
				if (i == 0 && (j == 1 || j == 2) && k == 2) {
					d.add(i, j, k, lava);
					continue;
				}
				d.add(i, j, k, j == 0 || j == 3 ? std : reinf);
			}
			d.add(0, 0, 0, machineStack(29, 1));
			d.finalizeDef();
			out.add(d);
		}

		// 3. Industrial Grinder (3x3x3 behind controller, std top/bot, reinf mid, water center)
		{
			MultiblockDef d = new MultiblockDef("Industrial Grinder", 28,
				"3x3x3: Std top/bot, Reinf mid, Water", "Controller in front of middle layer");
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int k = 1; k <= 3; k++) {
				if (i == 0 && j == 0 && k == 2) { d.add(i, j, k, water); continue; }
				d.add(i, j, k, j == 0 ? reinf : std);
			}
			d.add(0, 0, 0, machineStack(28, 1));
			d.finalizeDef();
			out.add(d);
		}

		// 4. Implosion Compressor (3x3x3 below controller)
		{
			MultiblockDef d = new MultiblockDef("Implosion Compressor", 31,
				"3x3x3 under controller, air center", "Reinforced faces/edges, Std corners");
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int k = -1; k <= 1; k++) {
				if (i == 0 && j == 0 && k == 0) continue;
				d.add(i, j - 2, k, (i == 0 || j == 0 || k == 0) ? reinf : std);
			}
			d.add(0, 0, 0, machineStack(31, 1));
			d.finalizeDef();
			out.add(d);
		}

		// 5. Vacuum Freezer (3x3x3 below controller)
		{
			MultiblockDef d = new MultiblockDef("Vacuum Freezer", 38,
				"3x3x3 under controller, air center", "Adv face centers, Reinforced rest");
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int k = -1; k <= 1; k++) {
				if (i == 0 && j == 0 && k == 0) continue;
				boolean center = (i == 0 && j == 0 && k != 0) || (i == 0 && j != 0 && k == 0) || (i != 0 && j == 0 && k == 0);
				d.add(i, j - 2, k, center ? adv : reinf);
			}
			d.add(0, 0, 0, machineStack(38, 1));
			d.finalizeDef();
			out.add(d);
		}

		// 6. Industrial Sawmill (3x1x3 below controller)
		{
			MultiblockDef d = new MultiblockDef("Industrial Sawmill", 32,
				"3x3 platform under controller", "8 Standard + 1 Reinforced center");
			for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
				d.add(i, -1, k, (i == 0 && k == 0) ? reinf : std);
			}
			d.add(0, 0, 0, machineStack(32, 1));
			d.finalizeDef();
			out.add(d);
		}

		// 7. Distillation Tower (3x5x3 behind controller, alternating std/adv)
		{
			MultiblockDef d = new MultiblockDef("Distillation Tower", 44,
				"3x5x3: alternating Std & Adv layers", "Air core on y=1..3");
			for (int i = -1; i <= 1; i++) for (int j = 0; j < 5; j++) for (int k = 1; k <= 3; k++) {
				if (i == 0 && k == 2 && j >= 1 && j <= 3) continue;
				d.add(i, j, k, (j % 2 == 0) ? std : adv);
			}
			d.add(0, 0, 0, machineStack(44, 1));
			d.finalizeDef();
			out.add(d);
		}

		// 8. Large Steam Turbine (3x3x4, hollow center, Standard casing)
		addTurbine(out, "Large Steam Turbine", 109, std, hInput, hOutput, hMaint, hDynamo);
		// 9. Large Gas Turbine (3x3x4, hollow center, Reinforced casing)
		addTurbine(out, "Large Gas Turbine", 108, reinf, hInput, hOutput, hMaint, hDynamo);
		// 10. Large Plasma Turbine (3x3x4, hollow center, Advanced casing)
		addTurbine(out, "Large Plasma Turbine", 117, adv, hInput, hOutput, hMaint, hDynamo);

		// 11. Thermal Boiler (3x3x3, hollow center, Reinforced casing)
		{
			MultiblockDef d = new MultiblockDef("Thermal Boiler", 110,
				"3x3x3 Reinf. Casing, air center", "Replace mid sides w/ Hatches");
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int k = 0; k <= 2; k++) {
				if (i == 0 && j == 0) {
					if (k == 0) d.add(i, j, k, machineStack(110, 1));
					else if (k == 2) d.add(i, j, k, hMaint);
					continue;
				}
				if (i == -1 && j == 0 && k == 1) { d.add(i, j, k, hInput); continue; }
				if (i == 1 && j == 0 && k == 1) { d.add(i, j, k, hOutput); continue; }
				d.add(i, j, k, reinf);
			}
			d.finalizeDef();
			out.add(d);
		}

		// 12. Fusion Reactor (15x3x15 torus from checkCoils / checkHulls / checkUpperOrLowerHulls)
		{
			MultiblockDef d = new MultiblockDef("Fusion Reactor", 80,
				"15x3x15 torus: Coils + Adv. Casings", "Swap marked slots for Inj./Ext.");
			int[][] coils = {
				{6,-1},{6,0},{6,1},{-6,-1},{-6,0},{-6,1},
				{5,-3},{5,-2},{5,2},{5,3},{-5,-3},{-5,-2},{-5,2},{-5,3},
				{4,-4},{4,4},{-4,-4},{-4,4},
				{3,-5},{3,5},{2,-5},{2,5},{-2,-5},{-2,5},{-3,-5},{-3,5},
				{1,-6},{1,6},{0,-6},{0,6},{-1,-6},{-1,6}
			};
			for (int[] c : coils) d.add(c[0], 0, c[1], fCoil);

			int[][] upperLower = {
				{6,0},{-6,0},{0,-6},{0,6},
				{5,-3},{5,-2},{5,2},{5,3},{-5,-3},{-5,-2},{-5,2},{-5,3},
				{4,-4},{4,4},{-4,-4},{-4,4},
				{3,-5},{3,5},{2,-5},{2,5},{-2,-5},{-2,5},{-3,-5},{-3,5}
			};
			for (int[] u : upperLower) {
				d.add(u[0], 1, u[1], adv);
				d.add(u[0], -1, u[1], adv);
			}

			int[][] midHull = {
				{6,-3},{6,-2},{6,2},{6,3},{-6,-3},{-6,-2},{-6,2},{-6,3},
				{3,-6},{3,6},{2,-6},{2,6},{-2,-6},{-2,6},{-3,-6},{-3,6},
				{-7,0},{7,0},{0,-7},{0,7},
				{-4,-2},{-4,2},{4,-2},{4,2},{-2,-4},{-2,4},{2,-4},{2,4},
				{5,0},{-5,0},{0,5}
			};
			for (int[] h : midHull) d.add(h[0], 0, h[1], adv);
			d.add(0, 0, -5, machineStack(80, 1));
			// Representative injector/extractor/energy slots
			d.add(4, 0, 3, fEnergy);
			d.add(-4, 0, 3, fEnergy);
			d.add(4, 0, -3, fEnergy);
			d.add(-4, 0, -3, fEnergy);
			d.add(1, 0, -5, fExtract);
			d.add(1, 0, 5, fExtract);
			d.add(-1, 1, -6, fInject);
			d.add(-1, -1, -6, fInject);
			d.finalizeDef();
			out.add(d);
		}

		return out;
	}

	private static void addTurbine(List<MultiblockDef> out, String name, int id, ItemStack casing,
			ItemStack hIn, ItemStack hOut, ItemStack hMaint, ItemStack hDyn) {
		MultiblockDef d = new MultiblockDef(name, id,
			"3x3x4 Casing shell, hollow 1x1x2 core", "Back: Dynamo | Sides: In/Out/Maint");
		for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) for (int k = 0; k <= 3; k++) {
			if (i == 0 && j == 0) {
				if (k == 0) d.add(i, j, k, machineStack(id, 1));
				else if (k == 3) d.add(i, j, k, hDyn);
				continue;
			}
			if (i == -1 && j == 0 && k == 1) { d.add(i, j, k, hIn); continue; }
			if (i == 1 && j == 0 && k == 1) { d.add(i, j, k, hOut); continue; }
			if (i == 0 && j == -1 && k == 2) { d.add(i, j, k, hMaint); continue; }
			d.add(i, j, k, casing);
		}
		d.finalizeDef();
		out.add(d);
	}

	public static final class Wrapper implements IRecipeWrapper {
		final MultiblockDef def;
		int layer = -1; // -1 = all layers

		Wrapper(MultiblockDef def) {
			this.def = def;
		}

		@Override
		public void getIngredients(IIngredients ingredients) {
			List<ItemStack> inputs = new ArrayList<ItemStack>();
			for (ItemStack s : def.bom) inputs.add(s.copy());
			ingredients.setInputs(ItemStack.class, inputs);
			ItemStack ctrl = def.controller();
			if (!ctrl.isEmpty()) ingredients.setOutput(ItemStack.class, ctrl);
		}

		@Override
		public boolean handleClick(Minecraft minecraft, int mouseX, int mouseY, int mouseButton) {
			if (mouseY >= 92 && mouseY <= 105) {
				if (mouseX >= 4 && mouseX <= 22) {
					layer = (layer <= -1) ? def.layers() - 1 : layer - 1;
					return true;
				}
				if (mouseX >= 25 && mouseX <= 51) {
					layer = -1;
					return true;
				}
				if (mouseX >= 54 && mouseX <= 72) {
					layer = (layer >= def.layers() - 1) ? -1 : layer + 1;
					return true;
				}
			}
			return false;
		}

		@Override
		public void drawInfo(Minecraft mc, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
			FontRenderer font = mc.fontRenderer;
			// Title
			font.drawString(def.name, 4, 2, 0xFF202020);
			// Preview box
			Gui.drawRect(3, 13, WIDTH - 3, 90, 0xFF1F1F1F);
			Gui.drawRect(4, 14, WIDTH - 4, 89, 0xFF353535);

			// Compute tight isometric bounding box & auto-scale
			int spanX = Math.max(1, def.maxX - def.minX + 1);
			int spanZ = Math.max(1, def.maxZ - def.minZ + 1);
			int spanY = Math.max(1, def.maxY - def.minY + 1);
			final double stepX = 6.5D;
			final double stepY = 7.8D;
			double isoW = (spanX + spanZ) * stepX;
			double isoH = (spanX + spanZ) * (stepX * 0.5D) + spanY * stepY;
			double scale = Math.min(1.0D, Math.min((WIDTH - 24.0D) / (isoW + 12.0D), 66.0D / (isoH + 12.0D)));
			if (spanX >= 10) scale = Math.min(scale, 0.46D);

			double midX = (def.minX + def.maxX) * 0.5D;
			double midY = (def.minY + def.maxY) * 0.5D;
			double midZ = (def.minZ + def.maxZ) * 0.5D;
			double cx = WIDTH * 0.5D;
			double cy = 52.0D;

			RenderHelper.enableGUIStandardItemLighting();
			GlStateManager.pushMatrix();
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
			GlStateManager.enableDepth();
			GlStateManager.enableRescaleNormal();
			float prevZ = mc.getRenderItem().zLevel;
			mc.getRenderItem().zLevel = 0.0F;
			int targetY = layer < 0 ? Integer.MIN_VALUE : (def.minY + layer);
			for (BlockPosEntry e : def.blocks) {
				if (layer >= 0 && e.y != targetY) continue;
				double rx = e.x - midX;
				double ry = e.y - midY;
				double rz = e.z - midZ;
				double sx = cx + (rx - rz) * stepX * scale - 8.0D * scale;
				double sy = cy + (rx + rz) * (stepX * 0.5D) * scale - ry * stepY * scale - 8.0D * scale;
				GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
				GlStateManager.pushMatrix();
				GlStateManager.translate(sx, sy, 100.0D);
				GlStateManager.scale(scale, scale, scale);
				mc.getRenderItem().renderItemIntoGUI(e.stack, 0, 0);
				GlStateManager.popMatrix();
			}
			mc.getRenderItem().zLevel = prevZ;
			GlStateManager.disableRescaleNormal();
			GlStateManager.disableDepth();
			GlStateManager.popMatrix();
			RenderHelper.disableStandardItemLighting();

			// Beveled layer buttons with hover + active states
			boolean hPrev = mouseY >= 92 && mouseY <= 105 && mouseX >= 4 && mouseX <= 22;
			boolean hAll  = mouseY >= 92 && mouseY <= 105 && mouseX >= 25 && mouseX <= 51;
			boolean hNext = mouseY >= 92 && mouseY <= 105 && mouseX >= 54 && mouseX <= 72;
			drawBtn(font, 4, 92, 18, 13, "<", hPrev, false);
			drawBtn(font, 25, 92, 26, 13, "All", hAll, layer < 0);
			drawBtn(font, 54, 92, 18, 13, ">", hNext, false);
			String label = layer < 0 ? ("All (" + def.layers() + "L)") : ("Layer " + (layer + 1) + "/" + def.layers());
			font.drawString(label, 76, 95, 0xFF333333);

			// Notes scaled slightly so they never touch HEI scroll buttons
			GlStateManager.pushMatrix();
			GlStateManager.scale(0.8F, 0.8F, 1.0F);
			font.drawString(def.note1, 5, 135, 0xFF333333);
			font.drawString(def.note2, 5, 146, 0xFF555555);
			GlStateManager.popMatrix();

			// BOM slot frames (supports up to 16 entries across 2 rows if a multiblock exceeds 8)
			int maxSlots = Math.min(16, def.bom.size());
			int row0 = Math.min(8, maxSlots);
			for (int i = 0; i < row0; i++) {
				int sx = 3 + i * 19;
				Gui.drawRect(sx, 127, sx + 18, 145, 0xFF373737);
				Gui.drawRect(sx + 1, 128, sx + 18, 145, 0xFFFFFFFF);
				Gui.drawRect(sx + 1, 128, sx + 17, 144, 0xFF8B8B8B);
			}
			for (int i = 8; i < maxSlots; i++) {
				int sx = 3 + (i - 8) * 19;
				Gui.drawRect(sx, 146, sx + 18, 164, 0xFF373737);
				Gui.drawRect(sx + 1, 147, sx + 18, 164, 0xFFFFFFFF);
				Gui.drawRect(sx + 1, 147, sx + 17, 163, 0xFF8B8B8B);
			}
		}

		private static void drawBtn(FontRenderer font, int x, int y, int w, int h, String txt, boolean hover, boolean active) {
			int face = active ? 0xFF9FB8D0 : (hover ? 0xFFDADADA : 0xFFC6C6C6);
			Gui.drawRect(x, y, x + w, y + h, 0xFF373737);
			Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, face);
			// Bevel highlight (top/left) and shadow (bottom/right)
			Gui.drawRect(x + 1, y + 1, x + w - 2, y + 2, 0xFFF2F2F2);
			Gui.drawRect(x + 1, y + 1, x + 2, y + h - 2, 0xFFF2F2F2);
			Gui.drawRect(x + 2, y + h - 2, x + w - 1, y + h - 1, 0xFF6E6E6E);
			Gui.drawRect(x + w - 2, y + 2, x + w - 1, y + h - 1, 0xFF6E6E6E);
			int tw = font.getStringWidth(txt);
			font.drawString(txt, x + (w - tw) / 2, y + (h - 7) / 2, 0xFF202020);
		}
	}

	private static final class Category implements IRecipeCategory<Wrapper> {
		private final IDrawable background;
		private final IDrawable icon;
		private final String title;

		Category(IGuiHelper gui) {
			this.background = gui.createBlankDrawable(WIDTH, HEIGHT);
			this.icon = gui.drawableBuilder(TAB_ICON, 0, 0, 16, 16).setTextureSize(16, 16).build();
			String key = I18n.format("nei.multiblocks");
			this.title = key.equals("nei.multiblocks") ? "Multiblock Structures" : key;
		}

		@Override public String getUid() { return UID; }
		@Override public String getTitle() { return title; }
		@Override public String getModName() { return "GregTech"; }
		@Override public IDrawable getBackground() { return background; }
		@Override public IDrawable getIcon() { return icon; }

		@Override
		public void setRecipe(IRecipeLayout recipeLayout, Wrapper wrapper, IIngredients ingredients) {
			IGuiItemStackGroup items = recipeLayout.getItemStacks();
			int maxSlots = Math.min(16, wrapper.def.bom.size());
			for (int i = 0; i < maxSlots; i++) {
				int x = 3 + (i % 8) * 19;
				int y = 127 + (i / 8) * 19;
				items.init(i, true, x, y);
				items.set(i, wrapper.def.bom.get(i));
			}
		}
	}
}
