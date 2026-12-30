package gregtechmod.api.world;

import java.util.Collection;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

public class GT_Worldgen_Ore_SingleBlock_UnderLava extends GT_Worldgen_Ore {
	public GT_Worldgen_Ore_SingleBlock_UnderLava(String aName, boolean aDefault, Block aBlock, int aBlockMeta, int aDimensionType, int aAmount, int aSize, int aProbability, int aMinY, int aMaxY, Collection<String> aBiomeList, boolean aAllowToGenerateinVoid) {
		super(aName, aDefault, aBlock, aBlockMeta, aDimensionType, aAmount, aSize, aProbability, aMinY, aMaxY, aBiomeList, aAllowToGenerateinVoid);
	}
	
	@Override
	public boolean executeCavegen(World aWorld, Random aRandom, String aBiome, int aDimensionType, int aChunkX, int aChunkZ, IChunkProvider aChunkGenerator, IChunkProvider aChunkProvider) {
		if (aDimensionType == mDimensionType && (mBiomeList.isEmpty() || mBiomeList.contains(aBiome)) && (mProbability <= 1 || aRandom.nextInt(mProbability) == 0)) {
			for (int i = 0; i < mAmount; i++) {
				int tX = aChunkX + aRandom.nextInt(16), tY = mMinY + aRandom.nextInt(mMaxY - mMinY), tZ = aChunkZ + aRandom.nextInt(16);
				Block tBlock = gregtechmod.api.util.GT112.block(aWorld, tX, tY, tZ);
		        if (((mAllowToGenerateinVoid&&aWorld.isAirBlock(new net.minecraft.util.math.BlockPos(tX, tY, tZ))) || (tBlock != null && (gregtechmod.api.util.GT112.replaceable(tBlock, aWorld, tX, tY, tZ, Blocks.STONE) || gregtechmod.api.util.GT112.replaceable(tBlock, aWorld, tX, tY, tZ, Blocks.END_STONE) || gregtechmod.api.util.GT112.replaceable(tBlock, aWorld, tX, tY, tZ, Blocks.NETHERRACK))))) {
		        	if (gregtechmod.api.util.GT112.block(aWorld, tX, tY+1, tZ) == Blocks.LAVA || gregtechmod.api.util.GT112.block(aWorld, tX, tY, tZ) == Blocks.FLOWING_LAVA) gregtechmod.api.util.GT112.setBlock(aWorld, tX, tY, tZ, mBlock, mBlockMeta, 0);
				}
	        }
			return true;
		}
        return false;
	}
}