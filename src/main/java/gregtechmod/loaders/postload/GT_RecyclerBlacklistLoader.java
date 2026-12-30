package gregtechmod.loaders.postload;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ConfigCategories;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class GT_RecyclerBlacklistLoader implements Runnable {
	@Override
	public void run() {
        GT_Log.log.info("Adding Stuff to the Recycler Blacklist.");
        
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.disabledrecipes, "easymobgrinderrecycling", true)) {
        	// Skeletons
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.ARROW			, 1		, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.BONE			, 1		, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.DYE			, 1		, 15));
			
			// Zombies
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.ROTTEN_FLESH	, 1		, 0));
			
			// Spiders
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.STRING			, 1		, 0));
			
			// Chicken Eggs
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.EGG			, 1		, 0));
        }
		if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.disabledrecipes, "easystonerecycling", true)) {
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SAND			, 1		, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 1));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 2));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 3));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 4));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 5));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 6));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE		, 1		, 7));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.GLASS			, 1		, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.GLASS_BOTTLE	, 1		, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.POTIONITEM		, 1		, 0));
			
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getSmeltingOutput(new ItemStack(Blocks.STONE, 1, 0), false, null));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.STONE			, 1		, 0)	, null										, null										, new ItemStack(Blocks.STONE, 1, 0)																										}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.COBBLESTONE	, 1		, 0)	, null										, null										, new ItemStack(Blocks.COBBLESTONE, 1, 0)																								}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.STONE			, 1		, 0)	, null										, new ItemStack(Blocks.STONE, 1, 0)			, null											, new ItemStack(Blocks.STONE, 1, 0)														}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.STONE			, 1		, 0)	, new ItemStack(Blocks.GLASS, 1, 0)			, new ItemStack(Blocks.STONE, 1, 0)																																					}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.COBBLESTONE	, 1		, 0)	, new ItemStack(Blocks.GLASS, 1, 0)			, new ItemStack(Blocks.COBBLESTONE, 1, 0)																																			}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.SANDSTONE		, 1		, 0)	, new ItemStack(Blocks.GLASS, 1, 0)			, new ItemStack(Blocks.SANDSTONE, 1, 0)																																				}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.SAND			, 1		, 0)	, new ItemStack(Blocks.GLASS, 1, 0)			, new ItemStack(Blocks.SAND, 1, 0)																																					}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.SANDSTONE		, 1		, 0)	, new ItemStack(Blocks.SANDSTONE, 1, 0)		, new ItemStack(Blocks.SANDSTONE, 1, 0)		, new ItemStack(Blocks.SANDSTONE, 1, 0)			, new ItemStack(Blocks.SANDSTONE, 1, 0)		, new ItemStack(Blocks.SANDSTONE, 1, 0)		}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.GLASS			, 1		, 0)																																																									}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.GLASS			, 1		, 0)	, new ItemStack(Blocks.GLASS, 1, 0)																																																}));
			GT_ModHandler.addToRecyclerBlackList(GT_ModHandler.getRecipeOutput(new ItemStack[] {new ItemStack(Blocks.GLASS			, 1		, 0)	, null, null, new ItemStack(Blocks.GLASS, 1, 0)																																													}));
			
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.GLASS_PANE			, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.COBBLESTONE			, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.COBBLESTONE_WALL		, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SANDSTONE_STAIRS		, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_STAIRS			, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_BRICK_STAIRS	, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.LIT_FURNACE			, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.FURNACE				, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_SLAB			, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.DOUBLE_STONE_SLAB		, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_SLAB			, 1	, 1));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.DOUBLE_STONE_SLAB		, 1	, 1));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_SLAB			, 1	, 3));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.DOUBLE_STONE_SLAB		, 1	, 3));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_SLAB			, 1	, 5));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.DOUBLE_STONE_SLAB		, 1	, 5));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_SLAB			, 1	, 7));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.DOUBLE_STONE_SLAB		, 1	, 7));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_PRESSURE_PLATE	, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE_BUTTON			, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONEBRICK			, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONEBRICK			, 1	, 1));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONEBRICK			, 1	, 2));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONEBRICK			, 1	, 3));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.STONE					, 1	, 0));
			GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.LEVER					, 1	, 0));
		}
		GT_ModHandler.addToRecyclerBlackList(new ItemStack(Items.SNOWBALL					, 1	));
		GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.ICE						, 1	));
		GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SNOW						, 1	));
		GT_ModHandler.addToRecyclerBlackList(new ItemStack(Blocks.SNOW_LAYER				, 1	));
	}
}
