package gregtechmod.integration.nei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.world.GT_Worldgen;
import gregtechmod.api.world.GT_Worldgen_Ore;
import gregtechmod.api.world.GT_Worldgen_Ore_SingleBlock;
import gregtechmod.api.world.GT_Worldgen_Ore_SingleBlock_UnderLava;
import gregtechmod.api.world.GT_Worldgen_Stone_Ore_SingleBlock;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.ITooltipCallback;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;

/**
 * GTNH-style Ore Generation tab for JEI/HEI reading live from
 * {@link GregTech_API#sWorldgenList}, so WorldGeneration.cfg edits show up directly.
 */
public final class GT_OreGenJEI {
	public static final String UID = "gregtech_addon.oregen";
	private static final int WIDTH = 162;
	private static final int HEIGHT = 104;

	private GT_OreGenJEI() {}

	public static void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new Category(registration.getJeiHelpers().getGuiHelper()));
	}

	public static void register(IModRegistry registry) {
		List<Wrapper> wrappers = new ArrayList<Wrapper>();
		if (GregTech_API.sWorldgenList != null) {
			for (GT_Worldgen gen : GregTech_API.sWorldgenList) {
				if (gen instanceof GT_Worldgen_Ore) {
					GT_Worldgen_Ore ore = (GT_Worldgen_Ore) gen;
					if (ore.mBlock != null && Item.getItemFromBlock(ore.mBlock) != Items.AIR) {
						wrappers.add(new Wrapper(ore));
					}
				}
			}
		}
		registry.addRecipes(wrappers, UID);
	}

	private static ItemStack stackOf(Block block, int meta) {
		if (block == null) return ItemStack.EMPTY;
		Item item = Item.getItemFromBlock(block);
		if (item == null || item == Items.AIR) return ItemStack.EMPTY;
		return new ItemStack(item, 1, meta);
	}

	private static String formatName(String raw) {
		String s = raw;
		int dot = s.lastIndexOf('.');
		if (dot >= 0) s = s.substring(dot + 1);
		s = s.replace("BlackGranite", "Blk. Granite").replace("RedGranite", "Red Granite");
		return s.replace('_', ' ');
	}

	private static String dimName(int dim) {
		if (dim == -1) return "Nether";
		if (dim == 1) return "The End";
		return "Overworld";
	}

	private static int dimColor(int dim) {
		if (dim == -1) return 0xFFAA2222;
		if (dim == 1) return 0xFF6644AA;
		return 0xFF227733;
	}

	private static String genType(GT_Worldgen_Ore ore) {
		if (ore instanceof GT_Worldgen_Stone_Ore_SingleBlock) return "Stone Layer";
		if (ore instanceof GT_Worldgen_Ore_SingleBlock_UnderLava) return "Under Lava";
		if (ore instanceof GT_Worldgen_Ore_SingleBlock) return "Single Block";
		return "Ore Vein";
	}

	public static final class Wrapper implements IRecipeWrapper {
		final GT_Worldgen_Ore ore;
		final ItemStack primary;
		final List<ItemStack> embedded = new ArrayList<ItemStack>();
		final List<Integer> embeddedChances = new ArrayList<Integer>();
		final String title;
		final String biomeSummary;
		final List<String> allBiomes = new ArrayList<String>();

		Wrapper(GT_Worldgen_Ore ore) {
			this.ore = ore;
			this.primary = stackOf(ore.mBlock, ore.mBlockMeta);
			this.title = formatName(ore.mWorldGenName);
			if (ore instanceof GT_Worldgen_Stone_Ore_SingleBlock) {
				GT_Worldgen_Stone_Ore_SingleBlock layer = (GT_Worldgen_Stone_Ore_SingleBlock) ore;
				Block[] ores = layer.getOres();
				int[] metas = layer.getOreMetas();
				int[] chances = layer.getOreChances();
				if (ores != null && metas != null && chances != null) {
					int count = Math.min(ores.length, Math.min(metas.length, chances.length));
					for (int i = 0; i < count; i++) {
						ItemStack st = stackOf(ores[i], metas[i]);
						if (!st.isEmpty()) {
							embedded.add(st);
							embeddedChances.add(Integer.valueOf(chances[i]));
						}
					}
				}
			}
			for (String b : ore.mBiomeList) {
				if (b != null && !b.isEmpty() && !allBiomes.contains(b)) {
					allBiomes.add(b);
				}
			}
			if (allBiomes.isEmpty()) {
				this.biomeSummary = "Any";
			} else {
				StringBuilder sb = new StringBuilder();
				int limit = Math.min(4, allBiomes.size());
				for (int i = 0; i < limit; i++) {
					if (i > 0) sb.append(", ");
					sb.append(allBiomes.get(i));
				}
				if (allBiomes.size() > limit) {
					sb.append(" (+").append(allBiomes.size() - limit).append(")");
				}
				this.biomeSummary = sb.toString();
			}
		}

		@Override
		public void getIngredients(IIngredients ingredients) {
			List<ItemStack> outputs = new ArrayList<ItemStack>();
			if (!primary.isEmpty()) outputs.add(primary.copy());
			for (ItemStack e : embedded) outputs.add(e.copy());
			ingredients.setOutputs(ItemStack.class, outputs);
		}

		@Override
		public List<String> getTooltipStrings(int mouseX, int mouseY) {
			if (!allBiomes.isEmpty() && mouseY >= 80 && mouseY <= 102 && mouseX >= 2 && mouseX <= WIDTH - 2) {
				List<String> lines = new ArrayList<String>();
				lines.add(TextFormatting.GOLD + "Biomes (" + allBiomes.size() + "):");
				StringBuilder row = new StringBuilder();
				for (int i = 0; i < allBiomes.size(); i++) {
					if (row.length() > 0) row.append(", ");
					row.append(allBiomes.get(i));
					if (row.length() > 38) {
						lines.add(TextFormatting.GRAY + row.toString());
						row.setLength(0);
					}
				}
				if (row.length() > 0) lines.add(TextFormatting.GRAY + row.toString());
				return lines;
			}
			return Collections.emptyList();
		}

		@Override
		public void drawInfo(Minecraft mc, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
			FontRenderer font = mc.fontRenderer;

			// Slot frame for primary ore/stone block
			drawSlotFrame(4, 4);
			for (int i = 0; i < Math.min(3, embedded.size()); i++) {
				drawSlotFrame(104 + i * 19, 4);
			}

			// Title + dimension badge (clipped cleanly before embedded ore slots)
			int maxTitleW = embedded.isEmpty() ? (WIDTH - 30) : 74;
			String drawTitle = font.getStringWidth(title) > maxTitleW ? font.trimStringToWidth(title, maxTitleW - 6) + ".." : title;
			font.drawString(drawTitle, 26, 4, 0xFF202020);
			String dim = dimName(ore.mDimensionType);
			font.drawString(dim, 26, 14, dimColor(ore.mDimensionType));

			// Subtle divider
			Gui.drawRect(4, 25, WIDTH - 4, 26, 0xFF9E9E9E);

			// Stats lines
			int maxYDisplay = Math.max(ore.mMinY, ore.mMaxY - 1);
			String heightStr = "Y " + ore.mMinY + " - " + maxYDisplay;
			String sizeStr = ore.mSize <= 0 ? "Single" : String.valueOf(ore.mSize);
			String chanceStr;
			if (ore.mProbability <= 1) {
				chanceStr = "100% / chunk";
			} else {
				double pct = 100.0D / ore.mProbability;
				String pctStr = pct >= 1.0D ? String.format("%.1f", pct) : String.format("%.2f", pct);
				chanceStr = "1/" + ore.mProbability + " chunks (" + pctStr + "%)";
			}

			font.drawString("Type: " + genType(ore), 4, 30, 0xFF333333);
			font.drawString("Height: " + heightStr + "  |  Size: " + sizeStr, 4, 40, 0xFF333333);

			// Depth bar (Y 0..128)
			int barX = 4;
			int barY = 51;
			int barW = WIDTH - 8;
			int barH = 6;
			Gui.drawRect(barX, barY, barX + barW, barY + barH, 0xFF373737);
			Gui.drawRect(barX + 1, barY + 1, barX + barW - 1, barY + barH - 1, 0xFF1E1E1E);
			int innerW = barW - 2;
			int lo = Math.max(0, Math.min(128, ore.mMinY));
			int hi = Math.max(lo + 1, Math.min(128, ore.mMaxY));
			int x1 = barX + 1 + (lo * innerW) / 128;
			int x2 = Math.max(x1 + 2, barX + 1 + (hi * innerW) / 128);
			if (x2 > barX + 1 + innerW) x2 = barX + 1 + innerW;
			Gui.drawRect(x1, barY + 1, x2, barY + barH - 1, dimColor(ore.mDimensionType) | 0xFF000000);

			font.drawString("Attempts: " + ore.mAmount + " / chunk", 4, 61, 0xFF333333);
			font.drawString("Chance: " + chanceStr, 4, 71, 0xFF333333);

			// Biomes (wrapped to 2 compact lines, full list in hover tooltip)
			int biomeColor = allBiomes.isEmpty() ? 0xFF227733 : 0xFF444444;
			String biomeText = "Biomes: " + biomeSummary;
			List<String> lines = font.listFormattedStringToWidth(biomeText, WIDTH - 8);
			for (int i = 0; i < Math.min(2, lines.size()); i++) {
				font.drawString(lines.get(i), 4, 83 + i * 9, biomeColor);
			}
		}

		private static void drawSlotFrame(int x, int y) {
			Gui.drawRect(x, y, x + 18, y + 18, 0xFF373737);
			Gui.drawRect(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
			Gui.drawRect(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
		}
	}

	private static final class Category implements IRecipeCategory<Wrapper> {
		private final IDrawable background;
		private final IDrawable icon;
		private final String title;

		Category(IGuiHelper gui) {
			this.background = gui.createBlankDrawable(WIDTH, HEIGHT);
			ItemStack ruby = (GregTech_API.sBlockList != null && GregTech_API.sBlockList.length > 2)
					? stackOf(GregTech_API.sBlockList[2], 3) : ItemStack.EMPTY;
			this.icon = gui.createDrawableIngredient(ruby.isEmpty() ? new ItemStack(Items.DIAMOND) : ruby);
			String key = I18n.format("nei.oregen");
			this.title = key.equals("nei.oregen") ? "Ore Generation" : key;
		}

		@Override public String getUid() { return UID; }
		@Override public String getTitle() { return title; }
		@Override public String getModName() { return "GregTech"; }
		@Override public IDrawable getBackground() { return background; }
		@Override public IDrawable getIcon() { return icon; }

		@Override
		public void setRecipe(IRecipeLayout recipeLayout, final Wrapper wrapper, IIngredients ingredients) {
			IGuiItemStackGroup items = recipeLayout.getItemStacks();
			items.init(0, false, 5, 5);
			items.set(0, wrapper.primary);

			final int extra = Math.min(3, wrapper.embedded.size());
			for (int i = 0; i < extra; i++) {
				items.init(i + 1, false, 105 + i * 19, 5);
				items.set(i + 1, wrapper.embedded.get(i));
			}

			items.addTooltipCallback(new ITooltipCallback<ItemStack>() {
				@Override
				public void onTooltip(int slotIndex, boolean input, ItemStack ingredient, List<String> tooltip) {
					if (slotIndex >= 1 && slotIndex <= extra) {
						int denom = wrapper.embeddedChances.get(slotIndex - 1).intValue();
						if (denom > 0) {
							tooltip.add(TextFormatting.YELLOW + "Spawns in layer: 1 in " + denom + " blocks");
						}
					} else if (slotIndex == 0 && wrapper.ore instanceof GT_Worldgen_Stone_Ore_SingleBlock) {
						tooltip.add(TextFormatting.GRAY + "Host stone layer (rare ores to the right)");
					}
				}
			});
		}
	}
}
