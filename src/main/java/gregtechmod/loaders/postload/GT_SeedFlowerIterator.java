package gregtechmod.loaders.postload;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_Items;
import gregtechmod.api.enums.Materials;
import gregtechmod.api.enums.OrePrefixes;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.api.util.GT_Utility;

import gregtechmod.common.GT_DummyWorld;
import gregtechmod.common.recipe.RecipeMaps;

import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;

public class GT_SeedFlowerIterator implements Runnable {
	@Override
	public void run() {
        GT_Log.log.info("Iterating through the Seed-List of ForgeHooks, with a brilliant and 100% Reflection-free Method, to add Recipes for gaining Seed Oil from Seeds.");
		boolean temp = false;
        try {
        	GT_DummyWorld tWorld = (GT_DummyWorld)GregTech_API.sDummyWorld;
			FluidStack tLiquid = FluidRegistry.getFluidStack("seedoil", 15);
			if (tLiquid == null && Loader.isModLoaded("forestry")) {
				// Forestry 5.8 registers this fluid as seed.oil. 4.16.44 looked up seedoil.
				tLiquid = forestry.core.fluids.Fluids.SEED_OIL.getFluid(15);
			}
			
			while (tWorld.mRandom.mIterationStep > 0) {
				ItemStack tSeed = ForgeHooks.getGrassSeed(tWorld.mRandom, 0);
				if (tSeed != null && !tSeed.isEmpty()) {
					if (tLiquid != null && GT_ModHandler.addSqueezerRecipe(tSeed, tLiquid, 15)) {
						temp = true;
					} else {
						tSeed = GT_Utility.copy(tSeed);
						tSeed.setCount(64);
						RecipeMaps.CENTRIFUGE.factory().EUt(5).duration(200).setShaped(true).input(tSeed).input(GT_Items.Cell_Empty.get(1)).output(GT_OreDictUnificator.get(OrePrefixes.cell, Materials.SeedOil)).buildAndRegister();
					}
				}
			}
			
			GT_Log.log.info("Iterating through the Grass-Flower-List of ForgeHooks, with a brilliant and 100% Reflection-free Method, to add Extractor Recipes for gaining more Dye from Flowers and also Compression Recipes for Plantballs.");
			tWorld.mRandom.mIterationStep = Integer.MAX_VALUE;
			BlockPos grassPos = new BlockPos(24, 64, 24);
			while (tWorld.mRandom.mIterationStep > 1) {
				int stepBefore = tWorld.mRandom.mIterationStep;
				try {
					// 1.12 ItemDye.applyBonemeal(stack, world, pos) returns at once unless the world is a WorldServer, so the iterator never moved.
					IBlockState state = tWorld.getBlockState(grassPos);
					if (state.getBlock() instanceof IGrowable) {
						IGrowable growable = (IGrowable) state.getBlock();
						if (growable.canGrow(tWorld, grassPos, state, false) && growable.canUseBonemeal(tWorld, tWorld.mRandom, grassPos, state)) {
							growable.grow(tWorld, tWorld.mRandom, grassPos, state);
						}
					}
					if (tWorld.mLastSetBlock != null) {
						ItemStack tColor = GT_ModHandler.getRecipeOutput(new ItemStack[] {tWorld.mLastSetBlock});
						if (GT_OreDictUnificator.isItemStackDye(tColor)) {
							tColor = GT_Utility.copy(tColor);
							tColor.grow(1);
							GT_ModHandler.addExtractionRecipe(tWorld.mLastSetBlock, tColor);
						}
						GT_ModHandler.addCompressionRecipe(GT_Utility.copy(8, tWorld.mLastSetBlock), GT_ModHandler.getIC2Item("plantBall", 1));
					}
				} catch(Throwable e) {
					GT_Log.log.warn("Minor Bug: Wasn't able to simulate the planting of a Flower with Bonemeal, to add Extractor Recipe for Dye:\n");
					GT_Log.log.catching(e);
				}
				if (tWorld.mRandom.mIterationStep >= stepBefore) break;
			}
        } catch (Throwable e) {
        	GT_Log.log.warn("failed to iterate somehow, maybe it's your Forge Version causing it. But it's not that important\n");
        	GT_Log.log.catching(e);
        }
        
		if (temp) {
			GT_Log.log.info("Forestry was properly loaded, so the Seed Recipes got added to the Squeezer.");
		} else {
			GT_Log.log.info("Forestry was NOT loaded, so the Recipes got added to the Industrial Centrifuge.");
			RecipeMaps.CENTRIFUGE.factory().EUt(5).duration(200).setShaped(true).input(new ItemStack(Items.MELON_SEEDS, 64, 0)).input(GT_Items.Cell_Empty.get(1)).output(GT_OreDictUnificator.get(OrePrefixes.cell, Materials.SeedOil)).buildAndRegister();
			RecipeMaps.CENTRIFUGE.factory().EUt(5).duration(200).setShaped(true).input(new ItemStack(Items.PUMPKIN_SEEDS, 64, 0)).input(GT_Items.Cell_Empty.get(1)).output(GT_OreDictUnificator.get(OrePrefixes.cell, Materials.SeedOil)).buildAndRegister();
			RecipeMaps.CENTRIFUGE.factory().EUt(5).duration(200).setShaped(true).input(new ItemStack(Items.WHEAT_SEEDS, 64, 0)).input(GT_Items.Cell_Empty.get(1)).output(GT_OreDictUnificator.get(OrePrefixes.cell, Materials.SeedOil)).buildAndRegister();
	    }
		
        GT_ModHandler.addExtractionRecipe(new ItemStack(Blocks.RED_FLOWER, 1, 0), new ItemStack(Items.DYE, 3, 1));
        GT_ModHandler.addExtractionRecipe(new ItemStack(Blocks.YELLOW_FLOWER, 1, 0), new ItemStack(Items.DYE, 3, 11));
	}
}
