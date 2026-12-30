package gregtechmod;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ConfigCategories;
import gregtechmod.api.enums.GT_Items;
import gregtechmod.api.enums.GT_ToolDictNames;
import gregtechmod.api.enums.Materials;
import gregtechmod.api.enums.OrePrefixes;
import gregtechmod.api.interfaces.IMetaTileEntity;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.api.util.GT_RecipeRegistrator;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.common.GT_OreDictHandler;
import gregtechmod.common.RecipeHandler;
import gregtechmod.common.recipe.RecipeMaps;
import gregtechmod.loaders.load.GT_ItemIterator;
import gregtechmod.loaders.load.GT_LiquidAndFuelLoader;
import gregtechmod.loaders.postload.GT_BlockResistanceLoader;
import gregtechmod.loaders.postload.GT_BookAndLootLoader;
import gregtechmod.loaders.postload.GT_CraftingRecipeLoader;
import gregtechmod.loaders.postload.GT_CropLoader;
import gregtechmod.loaders.postload.GT_ItemMaxStacksizeLoader;
import gregtechmod.loaders.postload.GT_MachineRecipeLoader;
import gregtechmod.loaders.postload.GT_MinableRegistrator;
import gregtechmod.loaders.postload.GT_RecyclerBlacklistLoader;
import gregtechmod.loaders.postload.GT_RecyclingRecipeLoader;
import gregtechmod.loaders.postload.GT_ScrapboxDropLoader;
import gregtechmod.loaders.postload.GT_SeedFlowerIterator;
import gregtechmod.loaders.postload.GT_UUMRecipeLoader;
import gregtechmod.loaders.postload.GT_Worldgenloader;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import gregtechmod.compat.net.minecraftforge.fluids.FluidContainerRegistry;
import gregtechmod.compat.net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.ShapedOreRecipe;

/**
 * 4.16.44 load and postload, moved so crafting recipes register while the 1.12.2 recipe registry is open.
 */
public final class GT_LoadPhase {
	private GT_LoadPhase() {}

	public static void load() {
		if (GT_Mod.mDoNotInit || GregTech_API.sLoadStarted) return;
    	
        ItemStack slag = GT_ModHandler.getTEItem("slag", 1L);
        ItemStack slagRich = GT_ModHandler.getTEItem("slagRich", 1L);
        ItemStack rockwool = GT_ModHandler.getTEItem("rockwool", 1L);
        ItemStack hardenedGlass = null;
        if (Loader.isModLoaded("thermalfoundation")) {
        	try {
        		// 1.12 moved these out of Thermal Expansion. Lead glass is the hardened-glass successor.
        		if (slag == null) slag = cofh.thermalfoundation.item.ItemMaterial.crystalSlag;
        		if (slagRich == null) slagRich = cofh.thermalfoundation.item.ItemMaterial.crystalSlagRich;
        		if (rockwool == null) rockwool = cofh.thermalfoundation.block.BlockRockwool.rockwoolWhite;
        		hardenedGlass = cofh.thermalfoundation.block.BlockGlass.glassLead;
        	} catch (Throwable e) {}
        }
        GT_Items.TE_Slag.set(slag);
        GT_Items.TE_Slag_Rich.set(slagRich);
        GT_Items.TE_Rockwool.set(rockwool);
        if (hardenedGlass != null && !hardenedGlass.isEmpty()) {
        	GT_Items.TE_Hardened_Glass.set(hardenedGlass);
        }
    	
    	for (Runnable tRunnable : GregTech_API.sBeforeGTLoad) {
    		try {
    			tRunnable.run();
    		} catch(Throwable e) {
    			GT_Log.log.catching(e);
    		}
    	}
    	
    	checkVersions();
        GT_Log.log.info("Beginning Load-Phase.");
    	GregTech_API.sLoadStarted = true;
    	
		if (GT_Mod.sSortToTheEnd) {
			new GT_ItemIterator().run();
			GT_OreDictHandler.instance.registerUnificationEntries();
			new GT_LiquidAndFuelLoader().run();
		}
    	
		for (FluidContainerData tGregTech : FluidContainerRegistry.getRegisteredFluidContainerData()) {
			if (tGregTech.filledContainer.getItem() == Items.POTIONITEM) {
				tGregTech.fluid.amount = 0;
				break;
			}
		}
		
		// Changing blast resistance for reinforced stone, wither should break this
		try {
			ItemStack reinforcedStone = GT_ModHandler.getIC2Item("reinforcedStone", 1);
			ItemBlock block = (ItemBlock) reinforcedStone.getItem();
			java.lang.reflect.Field resistance = net.minecraft.block.Block.class.getDeclaredField("blockResistance");
			resistance.setAccessible(true);
			resistance.setFloat(block.getBlock(), 30.0F);
		} catch (Throwable e) {}
		
    	GregTech_API.sLoadFinished = true;
        GT_Log.log.info("Load-Phase finished!");
    	for (Runnable tRunnable : GregTech_API.sAfterGTLoad) {
    		try {
    			tRunnable.run();
    		} catch(Throwable e) {
    			GT_Log.log.catching(e);
    		}
    	}

	}

	public static void postload() {
		if (GT_Mod.mDoNotInit || GregTech_API.sPostloadStarted) return;
    	
    	for (Runnable tRunnable : GregTech_API.sBeforeGTPostload) {
    		try {
    			tRunnable.run();
    		} catch(Throwable e) {
    			GT_Log.log.catching(e);
    		}
    	}
    	
    	checkVersions();
    	
        GT_Log.log.info("Beginning PostLoad-Phase.");
    	GregTech_API.sPostloadStarted = true;
		
    	GT_Log.log.info("Adding Configs specific for MetaTileEntities");
        for(IMetaTileEntity tRunnable : GregTech_API.mMetaTileList) {
           try {
              if(tRunnable != null) {
                 tRunnable.onConfigLoad(GregTech_API.sMachineFile);
              }
           } catch (Throwable e) {
              GT_Log.log.catching(e);
           }
        }
    	
		if (GT_Mod.sSortToTheEnd) {
			GT_OreDictHandler.instance.registerUnificationEntries();
		} else {
			new GT_ItemIterator().run();
			GT_OreDictHandler.instance.registerUnificationEntries();
			new GT_LiquidAndFuelLoader().run();
		}
        
		new GT_BookAndLootLoader().run();
		new GT_ItemMaxStacksizeLoader().run();
		new GT_BlockResistanceLoader().run();
		new GT_RecyclerBlacklistLoader().run();
		new GT_MinableRegistrator().run();
		new GT_SeedFlowerIterator().run();
		new GT_CraftingRecipeLoader().run();
		new GT_MachineRecipeLoader().run();
		new GT_ScrapboxDropLoader().run();
		new GT_UUMRecipeLoader().run();
		new GT_CropLoader().run();
		new GT_Worldgenloader().run();
		new GT_RecyclingRecipeLoader().run();

        GT_RecipeRegistrator.registerUsagesForMaterials(new ItemStack(Blocks.PLANKS, 1), GT_OreDictUnificator.get(OrePrefixes.dust, Materials.Wood, 1L), null, false, true, false);
        
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.disabledrecipes, "ic2forgehammer", true)) 
            RecipeHandler.scheduleCraftingToRemove(new RecipeHandler.OutputMatcher(false, GT_Items.Tool_Hammer_Forge.getWildcard(1)));
        ItemStack tMat = new ItemStack(Items.IRON_INGOT);
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.PressurePlate", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE), false, tMat, tMat, null, null, null, null, null, null, null));
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Bucket", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Items.BUCKET), false, tMat, null, tMat, null, tMat, null, null, null, null));
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Minecart", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Items.MINECART), false, tMat, null, tMat, tMat, tMat, tMat, null, null, null));
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Door", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Items.IRON_DOOR), false, tMat, tMat, null, tMat, tMat, null, tMat, tMat, null));
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Cauldron", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Items.CAULDRON), false, tMat, null, tMat, tMat, null, tMat, tMat, tMat, tMat));
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Hopper", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Blocks.HOPPER), false, tMat, null, tMat, tMat, new ItemStack(Blocks.CHEST, 1, 0), tMat, null, tMat, null));
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Bars", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Blocks.IRON_BARS), false, tMat, tMat, tMat, tMat, tMat, tMat, null, null, null));
        tMat = new ItemStack(Items.GOLD_INGOT);
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Gold.PressurePlate", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(new ItemStack(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE), false, tMat, tMat, null, null, null, null, null, null, null));

        tMat = GT_OreDictUnificator.get(OrePrefixes.ingot, Materials.Rubber, 1L);
        final ItemStack rubberTrampoline = GT_ModHandler.getIC2Item("rubberTrampoline", 1);
        if (rubberTrampoline != null && GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Rubber.Sheet", true))
        	RecipeHandler.scheduleCraftingToRemove(new GT_RecipeRegistrator.DoubleMatcher(rubberTrampoline, false, tMat, tMat, tMat, tMat, tMat, tMat, null, null, null));
        
        RecipeHandler.executeOnFinish(() -> {
        	 if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.PressurePlate", true))
             	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE), "XXT", 'X', "plateIron", 'T', GT_ToolDictNames.craftingToolHardHammer.toString()));
             if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Bucket", true))
             	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Items.BUCKET), "XTX", " X ", 'X', "plateIron", 'T', GT_ToolDictNames.craftingToolHardHammer.toString()));
             if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Minecart", true))
             	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Items.MINECART), "XTX", "XXX", 'X', "plateIron", 'T', GT_ToolDictNames.craftingToolHardHammer.toString()));
             if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Door", true))
             	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Items.IRON_DOOR), "XX ", "XXT", "XX ", 'X', "plateIron", 'T', GT_ToolDictNames.craftingToolHardHammer.toString()));
             if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Cauldron", true))
             	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Items.CAULDRON), "X X", "XTX", "XXX", 'X', "plateIron", 'T', GT_ToolDictNames.craftingToolHardHammer.toString()));
             if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Hopper", true))
                 gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Blocks.HOPPER), "XWX", "XCX", " X ", 'X', "plateIron", 'W', GT_ToolDictNames.craftingToolWrench.toString(), 'C', "craftingChest"));
             if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Iron.Bars", true))
                 gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Blocks.IRON_BARS, 8), " W ", "XXX", "XXX", 'X', "stickIron", 'W', GT_ToolDictNames.craftingToolWrench.toString()));
             if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Gold.PressurePlate", true))
             	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE), "XXT", 'X', "plateGold", 'T', GT_ToolDictNames.craftingToolHardHammer.toString()));
             if (rubberTrampoline != null && GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.recipereplacements, "Rubber.Sheet", true))
                 gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), GT_ModHandler.getIC2Item("rubberTrampoline", 3), "XXX", "XXX", 'X', "plateRubber"));
        });
        
        GT_Log.log.info("Activating OreDictionary Handler, this can take some time, as it scans the whole OreDictionary");
        
        GT_Log.log.info("If your Log stops here, you were too impatient. Wait a bit more next time, before killing Minecraft with the Task Manager.");
        GT_OreDictHandler.instance.activateHandler();
        
        GT_Log.log.info("Activating Recipe handler");
        RecipeHandler.activateHandler();
        GT_Log.log.info("Congratulations, you have been waiting long enough. Have a Cake.");
        
        
        GT_Log.log.info("Adding Stone related Recipes");
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 0)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 7	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 1)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 0	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 2)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 0	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 3)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 0	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 4)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 0	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 5)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 0	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 6)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 0	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 7)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 0	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 8)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 15));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 9)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 8	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 10)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 8	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 11)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 8	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 12)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 8	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 13)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 8	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 14)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 8	));
        GT_ModHandler.addSmeltingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 15)			, new ItemStack(GregTech_API.sBlockList[5]	, 1	, 8	));
        
        RecipeMaps.ASSEMBLING.factory().EUt(4).duration(200).input(new ItemStack(GregTech_API.sBlockList[5], 1,  3)).output(new ItemStack(GregTech_API.sBlockList[5], 1,  4)).buildAndRegister();
        RecipeMaps.ASSEMBLING.factory().EUt(4).duration(200).input(new ItemStack(GregTech_API.sBlockList[5], 1, 11)).output(new ItemStack(GregTech_API.sBlockList[5], 1, 12)).buildAndRegister();
        RecipeMaps.ASSEMBLING.factory().EUt(4).duration(200).input(new ItemStack(GregTech_API.sBlockList[5], 1,  7)).output(new ItemStack(GregTech_API.sBlockList[5], 1,  6)).buildAndRegister();
        RecipeMaps.ASSEMBLING.factory().EUt(4).duration(200).input(new ItemStack(GregTech_API.sBlockList[5], 1, 15)).output(new ItemStack(GregTech_API.sBlockList[5], 1, 14)).buildAndRegister();
        
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(Blocks.STONEBRICK			, 1		, 3)	, new Object[] { new ItemStack(Blocks.DOUBLE_STONE_SLAB		, 1	, 8)	, GT_ToolDictNames.craftingToolFile });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 6)	, new Object[] { new ItemStack(GregTech_API.sBlockList[5]	, 1	, 7)	, GT_ToolDictNames.craftingToolFile });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 14)	, new Object[] { new ItemStack(GregTech_API.sBlockList[5]	, 1	, 15)	, GT_ToolDictNames.craftingToolFile });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(Blocks.COBBLESTONE			, 1		, 0)	, new Object[] { new ItemStack(Blocks.STONE					, 1	, 0)	, GT_ToolDictNames.craftingToolHardHammer });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(Blocks.STONEBRICK, 1, 2)		, 				  new Object[] { new ItemStack(Blocks.STONEBRICK			, 1	, 0)	, GT_ToolDictNames.craftingToolHardHammer });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 4)	, new Object[] { new ItemStack(GregTech_API.sBlockList[5]	, 1	, 3)	, GT_ToolDictNames.craftingToolHardHammer });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 1		, 12)	, new Object[] { new ItemStack(GregTech_API.sBlockList[5]	, 1	, 11)	, GT_ToolDictNames.craftingToolHardHammer });
        
        GT_ModHandler.addCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 4	, 3)				, new Object[] { "XX", "XX", 'X', new ItemStack(GregTech_API.sBlockList[5]	, 4	, 0) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 4	, 11)				, new Object[] { "XX", "XX", 'X', new ItemStack(GregTech_API.sBlockList[5]	, 4	, 8) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 4	, 3)				, new Object[] { "XX", "XX", 'X', new ItemStack(GregTech_API.sBlockList[5]	, 4	, 7) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(GregTech_API.sBlockList[5]	, 4	, 11)				, new Object[] { "XX", "XX", 'X', new ItemStack(GregTech_API.sBlockList[5]	, 4	, 15) });
        
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(Blocks.DOUBLE_STONE_SLAB	, 1	, 8)	, false				, new Object[] { new ItemStack(Blocks.DOUBLE_STONE_SLAB			, 1	, 0) });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(Blocks.DOUBLE_STONE_SLAB	, 1	, 0)	, false				, new Object[] { new ItemStack(Blocks.DOUBLE_STONE_SLAB			, 1	, 8) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.DOUBLE_STONE_SLAB			, 1	, 0)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.STONE_SLAB	, 1	, 0) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.COBBLESTONE				, 1	, 0)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.STONE_SLAB	, 1	, 3) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.BRICK_BLOCK				, 1	, 0)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.STONE_SLAB	, 1	, 4) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.STONEBRICK					, 1	, 0)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.STONE_SLAB	, 1	, 5) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.NETHER_BRICK				, 1	, 0)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.STONE_SLAB	, 1	, 6) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.QUARTZ_BLOCK				, 1	, 0)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.STONE_SLAB	, 1	, 7) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.DOUBLE_STONE_SLAB			, 1	, 8)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.STONE_SLAB	, 1	, 8) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.PLANKS						, 1	, 0)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.WOODEN_SLAB, 1	, 0) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.PLANKS						, 1	, 1)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.WOODEN_SLAB, 1	, 1) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.PLANKS						, 1	, 2)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.WOODEN_SLAB, 1	, 2) });
        GT_ModHandler.addCraftingRecipe(new ItemStack(Blocks.PLANKS						, 1	, 3)	, false	, false		, new Object[] { "B", "B", 'B', new ItemStack(Blocks.WOODEN_SLAB, 1	, 3) });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(Items.STICK				, 2	, 0)	, false				, new Object[] { new ItemStack(Blocks.DEADBUSH, 1, 32767) });
        GT_ModHandler.addShapelessCraftingRecipe(new ItemStack(Items.STICK				, 2	, 0)	, false				, new Object[] { new ItemStack(Blocks.TALLGRASS, 1, 0) });
        
        ItemStack tStack = GT_ModHandler.removeRecipe(new ItemStack(Blocks.PLANKS, 1, 0), null, null, new ItemStack(Blocks.PLANKS, 1, 0));
        if (tStack != null) {
        	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), GT_Utility.copyAmount(GT_Mod.sNerfedWoodPlank ? (tStack.getCount()) : ((tStack.getCount() * 5 / 4)), tStack), "S", "P", "P", 'P', "plankWood", 'S', GT_ToolDictNames.craftingToolSaw.toString()));
        	gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), GT_Utility.copyAmount(GT_Mod.sNerfedWoodPlank ? ((tStack.getCount() / 2)) : (tStack.getCount()), tStack), "P", "P", 'P', "plankWood"));
        }
        
        GT_ModHandler.addCraftingRecipe(new ItemStack(Items.COMPARATOR, 1, 0), false, false, new Object[] { " T ", "TQT", "SSS", 'Q', "craftingQuartz", 'S', "stoneSmooth", 'T', "craftingRedstoneTorch" });
        gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), GT_ModHandler.getIC2Item("ironFence", 6L), "XXX", "XXX", " W ", 'X', "stickIron", 'W', GT_ToolDictNames.craftingToolWrench.toString()));
        gregtechmod.api.util.GT_CraftingRegistry.add(new ShapedOreRecipe(new net.minecraft.util.ResourceLocation("gregtech_addon", "ore_" + java.util.UUID.randomUUID()), new ItemStack(Blocks.WOODEN_PRESSURE_PLATE, 1, 0), new Object[] { "PP", 'P', "plankWood" }));
		/*
		GT_Log.log.info("Adding Default Description Set of the Computer Cube");
		GT_ComputercubeDescription.addStandardDescriptions();
		*/
        if (GT_Mod.sNerfedWoodenTools) {
    		GT_Log.log.info("Nerfing Wood Tool Durability");
        	Items.WOODEN_SWORD.setMaxDamage(12);
        	Items.WOODEN_PICKAXE.setMaxDamage(12);
        	Items.WOODEN_SHOVEL.setMaxDamage(12);
        	Items.WOODEN_AXE.setMaxDamage(12);
        	Items.WOODEN_HOE.setMaxDamage(12);
        }
        
        if (GT_Mod.sNerfedStoneTools) {
    		GT_Log.log.info("Nerfing Stone Tool Durability");
        	Items.STONE_SWORD.setMaxDamage(48);
        	Items.STONE_PICKAXE.setMaxDamage(48);
        	Items.STONE_SHOVEL.setMaxDamage(48);
        	Items.STONE_AXE.setMaxDamage(48);
        	Items.STONE_HOE.setMaxDamage(48);
        }
        
		if (!GT_Mod.instance.isClientSide()) {
			GT_Log.log.info("Starting Cover Load Phase Serverside");
			GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateSilver")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateRuby")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateSapphire")		, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateAluminium")		, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateTitanium")		, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateChrome")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateSteel")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateBrass")			, "");
			GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateLead")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateElectrum")		, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateZinc")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateOlivine")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateGreenSapphire")	, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("platePlatinum")		, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateTungsten")		, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateNickel")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateTungstenSteel")	, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateAlloyIridium")	, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateInvar")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateOsmium")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateIridium")			, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateDenseBronze")		, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateGarnetYellow")	, "");
	    	GregTech_API.registerCover(GT_OreDictUnificator.getOres("plateGarnetRed")		, "");
	    	
	    	for (Runnable tRunnable : GregTech_API.sGTCoverload) {
	    		try {
	    			tRunnable.run();
	    		} catch(Throwable e) {
	    			GT_Log.log.catching(e);
	    		}
	    	}
		}
		
		for (FluidContainerData tGregTech : FluidContainerRegistry.getRegisteredFluidContainerData()) {
			if (tGregTech.filledContainer.getItem() == Items.POTIONITEM) {
				tGregTech.fluid.amount = 0;
				break;
			}
		}
		
        GT_Log.log.info("Adding buffered Recipes.");
        GT_ModHandler.stopBufferingCraftingRecipes();
        
    	GregTech_API.sPostloadFinished = true;
        GT_Log.log.info("PostLoad-Phase finished!");
        
        if (GregTech_API.DEBUG_MODE) {
        	GT_Log.log.info("Channel dump skipped. 1.12.2 NetworkRegistry has no FMLEmbeddedChannel map.");
        }
        
    	for (Runnable tRunnable : GregTech_API.sAfterGTPostload) {
    		try {
    			tRunnable.run();
    		} catch(Throwable e) {
    			GT_Log.log.catching(e);
    		}
    	}
    	
    	GT_Log.log.info("Loading finished, deallocating temporary Init Variables.");
    	GregTech_API.sBeforeGTPreload = null;
    	GregTech_API.sAfterGTPreload = null;
    	GregTech_API.sBeforeGTLoad = null;
    	GregTech_API.sAfterGTLoad = null;
    	GregTech_API.sBeforeGTPostload = null;
    	GregTech_API.sAfterGTPostload = null;
	}

	/** Same identity check as 4.16.44. {@code GT_Mod.VERSION} stays the int 416. */
	static void checkVersions() {
		int version = GT_Mod.VERSION;
		if (version != GregTech_API.VERSION
				|| version != gregtechmod.api.metatileentity.BaseMetaTileEntity.VERSION
				|| version != gregtechmod.api.metatileentity.BaseMetaPipeEntity.VERSION
				|| version != gregtechmod.api.metatileentity.MetaTileEntity.VERSION
				|| version != gregtechmod.api.metatileentity.MetaPipeEntity.VERSION
				|| version != gregtechmod.api.util.GT_CircuitryBehavior.VERSION
				|| version != gregtechmod.api.util.GT_CoverBehavior.VERSION
				|| version != gregtechmod.api.util.GT_Config.VERSION
				|| version != gregtechmod.api.util.GT_LanguageManager.VERSION
				|| version != GT_ModHandler.VERSION
				|| version != GT_OreDictUnificator.VERSION
				|| version != gregtechmod.api.recipe.Recipe.VERSION
				|| version != GT_Utility.VERSION
				|| version != GT_RecipeRegistrator.VERSION
				|| version != gregtechmod.api.enums.Element.VERSION
				|| version != Materials.VERSION
				|| version != OrePrefixes.VERSION) {
			throw new gregtechmod.api.util.GT_ItsNotMyFaultException("One of your Mods included GregTech-API Files inside it's download, mention this to the Mod Author, who does this bad thing, and tell him/her to use reflection. I have added a Version check, to prevent Authors from breaking my Mod that way.");
		}
	}
}
