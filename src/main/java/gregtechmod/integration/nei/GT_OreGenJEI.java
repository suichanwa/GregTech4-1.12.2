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
	private static final int HEIGHT = 114;

	private static final int CHART_X = 4;
	private static final int CHART_Y = 48;
	private static final int CHART_W = WIDTH - 8; // 154 px
	private static final int CHART_H = 18;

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

	private static int oreAccentColor(GT_Worldgen_Ore ore) {
		String n = ore.mWorldGenName.toLowerCase(java.util.Locale.ROOT);
		if (n.contains("ruby"))          return 0xFFD93B4B;
		if (n.contains("sapphire"))      return 0xFF3E78D8;
		if (n.contains("iridium"))       return 0xFFD8DEE9;
		if (n.contains("galena"))        return 0xFF8C7AA9;
		if (n.contains("bauxite"))       return 0xFFD49A4A;
		if (n.contains("tetrahedrite"))  return 0xFFD97236;
		if (n.contains("cassiterite"))   return 0xFF9FB8C4;
		if (n.contains("nickel"))        return 0xFF56B4A9;
		if (n.contains("sphalerite"))    return 0xFFB8C962;
		if (n.contains("pyrite"))        return 0xFFD4B23F;
		if (n.contains("cinnabar"))      return 0xFFC9443B;
		if (n.contains("blackgranite"))  return 0xFF6B707C;
		if (n.contains("redgranite"))    return 0xFFB05A52;
		return dimColor(ore.mDimensionType);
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
			if (mouseX >= CHART_X && mouseX < CHART_X + CHART_W && mouseY >= CHART_Y && mouseY < CHART_Y + CHART_H) {
				int innerW = CHART_W - 2;
				int relX = Math.max(0, Math.min(innerW - 1, mouseX - (CHART_X + 1)));
				int hoveredY = (relX * 128) / innerW;
				boolean inBand = hoveredY >= ore.mMinY && hoveredY < ore.mMaxY;
				List<String> lines = new ArrayList<String>();
				lines.add(TextFormatting.GOLD + "Y = " + hoveredY + (inBand ? TextFormatting.GREEN + "  (Spawns here)" : TextFormatting.DARK_GRAY + "  (None)"));
				lines.add(TextFormatting.GRAY + "Range: Y " + ore.mMinY + " - " + Math.max(ore.mMinY, ore.mMaxY - 1) + (hoveredY < 5 && ore.mDimensionType == 0 ? " (Bedrock zone)" : ""));
				return lines;
			}
			if (!allBiomes.isEmpty() && mouseY >= 90 && mouseY <= 112 && mouseX >= 2 && mouseX <= WIDTH - 2) {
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

			// Y-level distribution graph (0..128) with gridlines, bedrock shading, and ore-colored bars
			int accent = oreAccentColor(ore);
			int accentDim = (accent & 0x00FFFFFF) | 0x66000000;
			int innerX = CHART_X + 1;
			int innerY = CHART_Y + 1;
			int innerW = CHART_W - 2;
			int innerH = CHART_H - 2;

			// Chart border + subtle dark panel
			Gui.drawRect(CHART_X, CHART_Y, CHART_X + CHART_W, CHART_Y + CHART_H, 0xFF5A5A5A);
			Gui.drawRect(innerX, innerY, innerX + innerW, innerY + innerH, 0xFF1E2228);

			// Bedrock zone tint (Y 0..4 in Overworld/Nether)
			if (ore.mDimensionType != 1) {
				int brEnd = innerX + Math.max(3, (5 * innerW) / 128);
				Gui.drawRect(innerX, innerY, brEnd, innerY + innerH, 0x33666666);
			}

			// Vertical gridlines every 32 Y-levels
			for (int gy = 32; gy < 128; gy += 32) {
				int gx = innerX + (gy * innerW) / 128;
				Gui.drawRect(gx, innerY, gx + 1, innerY + innerH, 0xFF2E3440);
			}

			// Draw spawn distribution bars (2px wide steps across 0..128)
			int minY = Math.max(0, Math.min(127, ore.mMinY));
			int maxY = Math.max(minY + 1, Math.min(128, ore.mMaxY));
			boolean vein = !(ore instanceof GT_Worldgen_Ore_SingleBlock) && !(ore instanceof GT_Worldgen_Ore_SingleBlock_UnderLava);
			for (int px = 0; px < innerW; px += 2) {
				int yLo = (px * 128) / innerW;
				int yHi = ((px + 2) * 128) / innerW;
				int mid = (yLo + yHi) / 2;
				if (mid < minY || mid >= maxY) continue;
				double weight = 1.0D;
				if (ore.mDimensionType == 0 && mid < 5) {
					weight = 0.25D; // Mostly replaced by bedrock
				} else if (vein) {
					int span = Math.max(1, maxY - minY);
					double edge = Math.min(mid - minY, maxY - 1 - mid) / Math.min(4.0D, Math.max(1.0D, span * 0.25D));
					weight = 0.45D + 0.55D * Math.min(1.0D, edge);
				}
				int barH = Math.max(2, (int) Math.round(weight * (innerH - 2)));
				int bx1 = innerX + px;
				int bx2 = Math.min(innerX + innerW, bx1 + 2);
				int by1 = innerY + innerH - barH;
				Gui.drawRect(bx1, by1, bx2, innerY + innerH, accentDim);
				// Crisp 1px bright cap on top of each bar
				Gui.drawRect(bx1, by1, bx2, by1 + 1, accent);
			}

			// Hover crosshair inside chart
			if (mouseX >= innerX && mouseX < innerX + innerW && mouseY >= innerY && mouseY < innerY + innerH) {
				Gui.drawRect(mouseX, innerY, mouseX + 1, innerY + innerH, 0xAAFFFFFF);
			}

			// Mini Y axis labels under chart (0, 32, 64, 96, 128)
			net.minecraft.client.renderer.GlStateManager.pushMatrix();
			net.minecraft.client.renderer.GlStateManager.scale(0.65F, 0.65F, 1.0F);
			int labelY = (int) ((CHART_Y + CHART_H + 1) / 0.65F);
			for (int gy = 0; gy <= 128; gy += 32) {
				String lbl = String.valueOf(gy);
				int lx = innerX + (gy * innerW) / 128;
				int lw = font.getStringWidth(lbl);
				int drawX = gy == 0 ? lx : (gy == 128 ? lx - (int) (lw * 0.65F) : lx - (int) (lw * 0.325F));
				font.drawString(lbl, (int) (drawX / 0.65F), labelY, 0xFF666666);
			}
			net.minecraft.client.renderer.GlStateManager.popMatrix();

			font.drawString("Attempts: " + ore.mAmount + " / chunk", 4, 73, 0xFF333333);
			font.drawString("Chance: " + chanceStr, 4, 83, 0xFF333333);

			// Biomes (wrapped to 2 compact lines, full list in hover tooltip)
			int biomeColor = allBiomes.isEmpty() ? 0xFF227733 : 0xFF444444;
			String biomeText = "Biomes: " + biomeSummary;
			List<String> lines = font.listFormattedStringToWidth(biomeText, WIDTH - 8);
			for (int i = 0; i < Math.min(2, lines.size()); i++) {
				font.drawString(lines.get(i), 4, 95 + i * 9, biomeColor);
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
