package gregtechmod.loaders.postload;

import gregtechmod.api.util.GT_Log;

public class GT_UUMRecipeLoader implements Runnable {
	@Override
	public void run() {
//        FIXME: UU M RECIPES
        GT_Log.log.info("Adding/Removing/Overloading UUM Recipes.");
        
//        UuIndex.instance.add(null, 0);
//        
//        
//        String tMat = "craftingUUMatter";
//        
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("gemRuby"			, 2)	, new Object[] {" UU", "UUU", "UU ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("gemSapphire"		, 2)	, new Object[] {"UU ", "UUU", " UU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("gemGreenSapphire"	, 2)	, new Object[] {" UU", "UUU", " UU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("gemOlivine"		, 2)	, new Object[] {"UU ", "UUU", "UU ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustIron", 4)				, new Object[] {"U U", " U ", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustGold", 2)				, new Object[] {" U ", "UUU", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustTin", 10)				, new Object[] {"   ", "U U", "  U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustCopper", 10)			, new Object[] {"  U", "U U", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustZinc", 10)				, new Object[] {"   ", "U U", "U  ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustNickel", 10)			, new Object[] {"U  ", "U U", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustLead", 14)				, new Object[] {"UUU", "UUU", "U  ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustSilver", 14)			, new Object[] {" U ", "UUU", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustPlatinum", 1)			, new Object[] {"  U", "UUU", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustTungsten", 6)			, new Object[] {"U  ", "UUU", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustGlowstone", 32)		, new Object[] {" U ", "U U", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustSmallOsmium", 1)		, new Object[] {"U U", "UUU", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustTitanium", 2)			, new Object[] {"UUU", " U ", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustAluminium", 16)		, new Object[] {" U ", " U ", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.get("dustRedstone", 24)			, new Object[] {"   ", " U ", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_OreDictUnificator.getFirstOre("dustNikolite", 12)	, new Object[] {"UUU", " U ", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.COAL, 8)							, new Object[] {"  U", "U  ", "  U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.ENDER_PEARL, 1)					, new Object[] {"UUU", "U U", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.BLAZE_ROD, 4)					, new Object[] {"U U", "UU ", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.WATERLILY, 32)					, new Object[] {"U U", "UUU", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.LEATHER, 32)						, new Object[] {"U U", " U ", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.STRING, 32)						, new Object[] {"U U", "   ", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.OBSIDIAN, 12)					, new Object[] {"U U", "U U", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.NETHERRACK, 16)					, new Object[] {"  U", " U ", "U  ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.WATER, 1)						, new Object[] {"   ", " U ", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.LAVA, 1)						, new Object[] {" U ", " U ", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.STONE, 16)						, new Object[] {"   ", " U ", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.LOG, 8, 0)						, new Object[] {" U ", "   ", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.LOG, 8, 1)						, new Object[] {"U  ", "   ", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.LOG, 8, 2)						, new Object[] {"  U", "   ", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.LOG, 8, 3)						, new Object[] {"   ", "U  ", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.GLASS, 32)						, new Object[] {" U ", "U U", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.GRASS, 16)						, new Object[] {"   ", "U  ", "U  ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.SANDSTONE, 16)					, new Object[] {"   ", "  U", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.MOSSY_COBBLESTONE, 16)			, new Object[] {"   ", " U ", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.SNOW, 16)						, new Object[] {"U U", "   ", "   ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.CACTUS, 48)						, new Object[] {" U ", "UUU", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.VINE, 24)						, new Object[] {"U  ", "U  ", "U  ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.DYE, 9, 4)						, new Object[] {" U ", " U ", " UU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.FEATHER, 32)						, new Object[] {" U ", " U ", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.GUNPOWDER, 15)					, new Object[] {"UUU", "U  ", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.CLAY_BALL, 48)					, new Object[] {"UU ", "U  ", "UU ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.DYE, 32, 3)						, new Object[] {"UU ", "  U", "UU ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.DYE, 48, 0)						, new Object[] {" UU", " UU", " U ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.REEDS, 48)						, new Object[] {"U U", "U U", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.FLINT, 32)						, new Object[] {" U ", "UU ", "UU ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Items.BONE, 32)						, new Object[] {"U  ", "UU ", "U  ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.STONEBRICK, 48, 3)				, new Object[] {"UU ", "UU ", "U  ", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(new ItemStack(Blocks.MYCELIUM, 24)					, new Object[] {"   ", "U U", "UUU", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_ModHandler.getIC2Item("resin", 21)				, new Object[] {"U U", "   ", "U U", true, 'U', tMat});
//        GT_ModHandler.addUUMRecipe(GT_ModHandler.getIC2Item("iridiumOre", 1)			, new Object[] {"UUU", " U ", "UUU", true, 'U', tMat});
	}
}