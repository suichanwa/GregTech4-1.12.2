package gregtechmod.loaders.load;

import gregtechmod.api.enums.GT_Items;
import gregtechmod.api.enums.Materials;
import gregtechmod.api.enums.OrePrefixes;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.api.util.GT_Utility;

import gregtechmod.common.GT_FluidRegistry;
import gregtechmod.common.recipe.RecipeMaps;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import gregtechmod.compat.net.minecraftforge.fluids.FluidContainerRegistry;
import gregtechmod.compat.net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class GT_LiquidAndFuelLoader implements Runnable {
	@Override
	public void run() {
        GT_Log.log.info("Grabbing Liquids of other Mods to register Liquid Cells, and adding Liquid Transposer Recipes for them");

        ItemStack tStack = GT_ModHandler.getRCItem("fluid.creosote.cell", 1);
        FluidStack tLiquid = GT_Utility.getFluidForFilledItem(tStack);;
        
        if (tLiquid != null) {
        	tLiquid = tLiquid.copy();
        	tLiquid.amount = 1000;
        	Materials.Creosote.mFluid = tLiquid;
        }

        Materials.Water.mFluid = Materials.Ice.mFluid = GT_ModHandler.getWater(1000);
        Materials.Lava.mFluid = GT_ModHandler.getLava(1000);
        // IC2 2.8 fluid cells are not registered in the 1.7 container list, so the cell lookup is null.
        // The fluid is still FluidName.getName(), and that cell is the filled container for the empty cell.
        adoptIC2CellFluid(Materials.ConstructionFoam, "CFCell", "ic2construction_foam");
        adoptIC2CellFluid(Materials.UUMatter, "uuMatterCell", "ic2uu_matter");
        
        if (null != (tLiquid = FluidRegistry.getFluidStack("oil"			, 1000))) {Materials.Oil.mFluid								= tLiquid.copy(); FluidContainerRegistry.registerFluidContainer(new FluidContainerData(tLiquid, tStack = GT_OreDictUnificator.get(OrePrefixes.cell, Materials.Oil		, 1), GT_ModHandler.getEmptyCell(1))); GT_ModHandler.addLiquidTransposerRecipe(GT_ModHandler.getEmptyCell(1), tLiquid, tStack, 160);}
		if (null != (tLiquid = FluidRegistry.getFluidStack("fuel"			, 1000))) {Materials.Fuel.mFluid							= tLiquid.copy(); FluidContainerRegistry.registerFluidContainer(new FluidContainerData(tLiquid, tStack = GT_OreDictUnificator.get(OrePrefixes.cell, Materials.Fuel		, 1), GT_ModHandler.getEmptyCell(1))); GT_ModHandler.addLiquidTransposerRecipe(GT_ModHandler.getEmptyCell(1), tLiquid, tStack, 160);}
		if (null != (tLiquid = FluidRegistry.getFluidStack("bioethanol"		, 1000))) {Materials.Ethanol.mFluid							= tLiquid.copy(); FluidContainerRegistry.registerFluidContainer(new FluidContainerData(tLiquid, tStack = GT_OreDictUnificator.get(OrePrefixes.cell, Materials.Ethanol	, 1), GT_ModHandler.getEmptyCell(1))); GT_ModHandler.addLiquidTransposerRecipe(GT_ModHandler.getEmptyCell(1), tLiquid, tStack, 160);}
		if (null != (tLiquid = FluidRegistry.getFluidStack("biomass"		, 1000))) {Materials.Biomass.mFluid							= tLiquid.copy(); FluidContainerRegistry.registerFluidContainer(new FluidContainerData(tLiquid, tStack = GT_OreDictUnificator.get(OrePrefixes.cell, Materials.Biomass	, 1), GT_ModHandler.getEmptyCell(1))); GT_ModHandler.addLiquidTransposerRecipe(GT_ModHandler.getEmptyCell(1), tLiquid, tStack, 160);}
		if (null != (tLiquid = FluidRegistry.getFluidStack("ice"			, 1000))) {Materials.Water.mSolid = Materials.Ice.mSolid	= tLiquid.copy(); FluidContainerRegistry.registerFluidContainer(new FluidContainerData(tLiquid, tStack = GT_OreDictUnificator.get(OrePrefixes.cell, Materials.Ice		, 1), GT_ModHandler.getEmptyCell(1))); GT_ModHandler.addLiquidTransposerRecipe(GT_ModHandler.getEmptyCell(1), tLiquid, tStack, 160);}
		if (null != (tLiquid = FluidRegistry.getFluidStack("seedoil"		, 1000))) {Materials.SeedOil.mFluid							= tLiquid.copy(); FluidContainerRegistry.registerFluidContainer(new FluidContainerData(tLiquid, tStack = GT_OreDictUnificator.get(OrePrefixes.cell, Materials.SeedOil	, 1), GT_ModHandler.getEmptyCell(1))); GT_ModHandler.addLiquidTransposerRecipe(GT_ModHandler.getEmptyCell(1), tLiquid, tStack, 160);}
		if (null != (tLiquid = FluidRegistry.getFluidStack("creosote"		, 1000))) {Materials.Creosote.mFluid						= tLiquid.copy(); FluidContainerRegistry.registerFluidContainer(new FluidContainerData(tLiquid, tStack = GT_OreDictUnificator.get(OrePrefixes.cell, Materials.Creosote	, 1), GT_ModHandler.getEmptyCell(1))); GT_ModHandler.addLiquidTransposerRecipe(GT_ModHandler.getEmptyCell(1), tLiquid, tStack, 160);}
		
		GT_FluidRegistry.addFluid("heliumplasma"		, null					, Materials.Helium			, OrePrefixes.cellPlasma, 3, GT_ModHandler.getEmptyCell(1));
		
		GT_FluidRegistry.addFluid("hydrogen"			, null					, Materials.Hydrogen		, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("deuterium"			, null					, Materials.Deuterium		, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("tritium"				, null					, Materials.Tritium			, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("helium"				, null					, Materials.Helium			, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("helium-3"			, null					, Materials.Helium_3		, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("methane"				, null					, Materials.Methane			, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("nitrogen"			, null					, Materials.Nitrogen		, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("nitrogendioxide"		, null					, Materials.NitrogenDioxide	, OrePrefixes.cell, 2, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("steam"				, null					, Materials.Water			, 2, null, null);
		
		Materials.Ice.mGas = Materials.Water.mGas;
		
		GT_FluidRegistry.addFluid("wolframium"			, null					, Materials.Tungsten		, OrePrefixes.cell, 0, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("lithium"				, null					, Materials.Lithium			, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("silicon"				, null					, Materials.Silicon			, OrePrefixes.cell, 0, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("berylium"			, null					, Materials.Beryllium		, OrePrefixes.cell, 0, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("calcium"				, null					, Materials.Calcium			, OrePrefixes.cell, 0, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("sodium"				, null					, Materials.Sodium			, OrePrefixes.cell, 0, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("chlorine"			, null					, Materials.Chlorine		, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("potassium"			, null					, Materials.Potassium		, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("mercury"				, null					, Materials.Mercury			, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("nitrofuel"			, null					, Materials.NitroFuel		, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("sodiumpersulfate"	, null					, Materials.SodiumPersulfate, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("sulfuricacid"		, null					, Materials.SulfuricAcid	, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("calciumcarbonate"	, null					, Materials.Calcite			, OrePrefixes.cell, 0, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("glyceryl"			, null					, Materials.Glyceryl		, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		GT_FluidRegistry.addFluid("nitrocoalfuel"		, null					, Materials.NitroCoalFuel	, OrePrefixes.cell, 1, GT_ModHandler.getEmptyCell(1));
		
        GT_Log.log.info("Initializing various Fuels.");
        RecipeMaps.HOT_FUELS.factory().EUt(20).duration(1000).input(new FluidStack(FluidRegistry.LAVA, 1000)).buildAndRegister();
        FluidStack hotCoolant = FluidRegistry.getFluidStack("ic2hot_coolant", 1000);
        FluidStack coolant = FluidRegistry.getFluidStack("ic2coolant", 1000);
        if (hotCoolant != null && coolant != null) {
            RecipeMaps.HOT_FUELS.factory().EUt(20).duration(1000).input(hotCoolant).output(coolant).buildAndRegister();
        }
        RecipeMaps.MAGIC_FUELS.factory().EUt(20).duration(500).input(new ItemStack(Items.EXPERIENCE_BOTTLE, 1)).buildAndRegister();
        RecipeMaps.MAGIC_FUELS.factory().EUt(24).duration(3125).input(new ItemStack(Items.GHAST_TEAR, 1)).buildAndRegister();
        RecipeMaps.MAGIC_FUELS.factory().EUt(20).duration(Materials.NetherStar.mFuelPower * 2 / 20).input(new ItemStack(Blocks.BEACON, 1)).buildAndRegister();
		
        FluidStack steam = null;
        if ((steam = GT_ModHandler.getSteam(2)) != null) 	 RecipeMaps.STEAM_FUELS.factory().EUt(1).duration(1).input(steam).buildAndRegister();
        if ((steam = GT_ModHandler.getIC2Steam(2)) != null)  RecipeMaps.STEAM_FUELS.factory().EUt(1).duration(1).input(steam).buildAndRegister();

        // BuildCraft 7.99 (1.12.2) fuel/oil fluids for Diesel Generator (EU per mB, matching Materials.Fuel = 128).
        addDieselFuel("fuel_light", 128);
        addDieselFuel("fuel_mixed_light", 64);
        addDieselFuel("fuel_mixed_heavy", 160);
        addDieselFuel("fuel_dense", 256);
        addDieselFuel("fuel_gaseous", 24);
        addDieselFuel("oil_distilled", 48);
        addDieselFuel("oil_heavy", 64);
        addDieselFuel("oil_dense", 96);
        addDieselFuel("oil", 32);
        
		GT_ModHandler.addBoilerFuel(GT_Utility.getFluidForFilledItem(GT_OreDictUnificator.get(OrePrefixes.cell, Materials.NitroCoalFuel)), 18000);
		GT_ModHandler.addBoilerFuel(GT_Utility.getFluidForFilledItem(GT_OreDictUnificator.get(OrePrefixes.cell, Materials.Lithium)), 24000);
	}

	private static void addDieselFuel(String fluidName, int euPerMb) {
		FluidStack fluid = FluidRegistry.getFluidStack(fluidName, 1);
		if (fluid == null) return;
		RecipeMaps.DIESEL_FUELS.factory().EUt(1).duration(euPerMb).input(fluid).buildAndRegister();
	}

	private static void adoptIC2CellFluid(Materials material, String ic2Item, String fluidName) {
		ItemStack cell = GT_ModHandler.getIC2Item(ic2Item, 1);
		FluidStack fluid = GT_Utility.getFluidForFilledItem(cell);
		if (fluid == null) {
			fluid = FluidRegistry.getFluidStack(fluidName, 1000);
		}
		if (fluid == null) {
			return;
		}
		fluid = fluid.copy();
		fluid.amount = 1000;
		material.mFluid = fluid;
		ItemStack empty = GT_ModHandler.getEmptyCell(1);
		if (cell != null && empty != null) {
			FluidContainerRegistry.registerFluidContainer(new FluidContainerData(fluid, cell, empty));
		}
	}
}
