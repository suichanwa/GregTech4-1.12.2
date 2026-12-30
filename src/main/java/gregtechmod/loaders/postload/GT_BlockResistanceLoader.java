package gregtechmod.loaders.postload;

import java.lang.reflect.Method;

import net.minecraftforge.fml.relauncher.ReflectionHelper;
import gregtechmod.GT_Mod;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;

public class GT_BlockResistanceLoader implements Runnable {
	@SuppressWarnings("unchecked")
	@Override
	public void run() {
    	Blocks.BRICK_BLOCK.setResistance(20.0F);
    	Blocks.HARDENED_CLAY.setResistance(15.0F);
    	Blocks.STAINED_HARDENED_CLAY.setResistance(15.0F);
    	Blocks.IRON_BLOCK.setResistance(30.0F);
    	Blocks.DIAMOND_BLOCK.setResistance(60.0F);
    	
    	if (GT_Mod.sHardRock) {
    		Blocks.STONE.setHardness(16.0F);
    		Blocks.BRICK_BLOCK.setHardness(32.0F);
    		Blocks.HARDENED_CLAY.setHardness(32.0F);
    		Blocks.STAINED_HARDENED_CLAY.setHardness(32.0F);
    		Blocks.COBBLESTONE.setHardness(12.0F);
    		Blocks.STONEBRICK.setHardness(24.0F);
    	}
    	
    	Blocks.BED.setHarvestLevel("axe", 0);
    	Blocks.HAY_BLOCK.setHarvestLevel("axe", 0);
    	Blocks.TNT.setHarvestLevel("pickaxe", 0);
    	Blocks.SPONGE.setHarvestLevel("axe", 0);
    	Blocks.MONSTER_EGG.setHarvestLevel("pickaxe", 0);
    	
	}
}
