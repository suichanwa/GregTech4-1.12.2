package gregtechmod.loaders.postload;

import gregtechmod.GT_Mod;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public class GT_ItemMaxStacksizeLoader implements Runnable {
	@Override
	public void run() {
        GT_Log.log.info("Changing maximum Stacksizes if configured.");
        
    	GT_ModHandler.getIC2Item("overclockerUpgrade", 1).getItem().setMaxStackSize(GT_Mod.sUpgradeCount);
    	Items.CAKE.setMaxStackSize(64);
    	
    	if (GT_Mod.sPlankStackSize < 64) {
	    	Item.getItemFromBlock(Blocks.WOODEN_SLAB).setMaxStackSize(GT_Mod.sPlankStackSize);
	    	Item.getItemFromBlock(Blocks.DOUBLE_WOODEN_SLAB).setMaxStackSize(GT_Mod.sPlankStackSize);
	    	Item.getItemFromBlock(Blocks.OAK_STAIRS).setMaxStackSize(GT_Mod.sPlankStackSize);
	    	Item.getItemFromBlock(Blocks.BIRCH_STAIRS).setMaxStackSize(GT_Mod.sPlankStackSize);
	    	Item.getItemFromBlock(Blocks.JUNGLE_STAIRS).setMaxStackSize(GT_Mod.sPlankStackSize);
	    	Item.getItemFromBlock(Blocks.SPRUCE_STAIRS).setMaxStackSize(GT_Mod.sPlankStackSize);
	    }
    	
    	if (GT_Mod.sBlockStackSize < 64) {
    		Item.getItemFromBlock(Blocks.STONE_SLAB).setMaxStackSize(GT_Mod.sBlockStackSize);
    		Item.getItemFromBlock(Blocks.DOUBLE_STONE_SLAB).setMaxStackSize(GT_Mod.sBlockStackSize);
    		Item.getItemFromBlock(Blocks.BRICK_STAIRS).setMaxStackSize(GT_Mod.sBlockStackSize);
    		Item.getItemFromBlock(Blocks.NETHER_BRICK_STAIRS).setMaxStackSize(GT_Mod.sBlockStackSize);
    		Item.getItemFromBlock(Blocks.SANDSTONE_STAIRS).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.STONE_BRICK_STAIRS).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.STONE_STAIRS).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.ICE).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.SOUL_SAND).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.GLOWSTONE).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.SNOW_LAYER).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.SNOW).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.IRON_BLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.GOLD_BLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.EMERALD_BLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.LAPIS_BLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.DIAMOND_BLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.CLAY).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.REDSTONE_LAMP).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.LIT_REDSTONE_LAMP).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.DIRT).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.GRASS).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.MYCELIUM).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.GRAVEL).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.SAND).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.BRICK_BLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.WOOL).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.MELON_BLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.PUMPKIN).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.LIT_PUMPKIN).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.DISPENSER).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.OBSIDIAN).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.PISTON).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.STICKY_PISTON).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.CRAFTING_TABLE).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.GLASS).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.JUKEBOX).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.ANVIL).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.CHEST).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.NOTEBLOCK).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.MOB_SPAWNER).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.BOOKSHELF).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.FURNACE).setMaxStackSize(GT_Mod.sBlockStackSize);
	    	Item.getItemFromBlock(Blocks.LIT_FURNACE).setMaxStackSize(GT_Mod.sBlockStackSize);
    	}
	}
}
