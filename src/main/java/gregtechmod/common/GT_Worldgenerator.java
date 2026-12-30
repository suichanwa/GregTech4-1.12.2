package gregtechmod.common;

import net.minecraft.init.Biomes;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.world.GT_Worldgen;

import java.util.Random;

import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkGeneratorEnd;
import net.minecraft.world.gen.ChunkGeneratorHell;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.MinecraftForge;

public class GT_Worldgenerator implements IWorldGenerator {
	
	public static boolean sAsteroids = true;
	public static boolean sGeneratedOres[] = new boolean[] {true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true};
	
	public GT_Worldgenerator() {
		MinecraftForge.EVENT_BUS.register(this);
		GameRegistry.registerWorldGenerator(this,1);
	}
	
	@SubscribeEvent
	public void receiveWorldgenEvent(net.minecraftforge.event.terraingen.PopulateChunkEvent.Post aEvent) {
		generate(aEvent.getRand(), aEvent.getChunkX(), aEvent.getChunkZ(), aEvent.getWorld(), aEvent.getGenerator(), aEvent.getWorld().getChunkProvider());
	}
	
	@Override
    public void generate(Random aRandom, int aX, int aZ, World aWorld, IChunkGenerator aChunkGenerator, IChunkProvider aChunkProvider) {
		aRandom = new Random(aRandom.nextInt());
		aX *= 16;
		aZ *= 16;
		Biome tBiome = aWorld.getBiome(new net.minecraft.util.math.BlockPos(aX+8, 0, aZ+8));
    	int tDimensionType = 0;
    	
    	if (tBiome.equals(Biomes.HELL) || aWorld.provider.getDimension() == -1 || aChunkGenerator instanceof ChunkGeneratorHell) {
    		tDimensionType = -1;
    	} else if (tBiome.equals(Biomes.SKY) || aWorld.provider.getDimension() == +1 || aChunkGenerator instanceof ChunkGeneratorEnd) {
    		generateEnd(aWorld, aRandom, aX, aZ, aChunkProvider, aChunkProvider);
    		tDimensionType = +1;
    	} else {
    		tDimensionType =  0;
    	}
    	
    	for (GT_Worldgen tWorldGen : GregTech_API.sWorldgenList) {
    		try {
    			tWorldGen.executeWorldgen(aWorld, aRandom, gregtechmod.api.GregTech_API.biomeName(tBiome), tDimensionType, aX, aZ, aChunkProvider, aChunkProvider);
    		} catch (Throwable e) {
    			GT_Log.log.catching(e);
    		}
    	}
    	
		Chunk tChunk = aWorld.getChunkFromBlockCoords(new net.minecraft.util.math.BlockPos(aX, 0, aZ));
    	if (tChunk != null) tChunk.setModified(true);
    }
    
    private void generateEnd(World aWorld, Random aRandom, int aX, int aZ, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
    	if (sAsteroids && aRandom.nextInt(100) == 0) {
    		int tPosY = 10 + aRandom.nextInt(237);
    		if (aRandom.nextInt(25) == 0) {
    			new GT_MinableOreGenerator(Blocks.END_STONE, 0, 100+aRandom.nextInt(101), true, Blocks.AIR).generate(aWorld, aRandom, aX + aRandom.nextInt(16), tPosY, aZ + aRandom.nextInt(16));
    			if (sGeneratedOres[9])
            		for (int i = 0; i < 5; i++)
            			new GT_MinableOreGenerator(GregTech_API.sBlockList[2], 9,16, true, Blocks.END_STONE).generate(aWorld, aRandom, aX - 8 + aRandom.nextInt(24), tPosY+aRandom.nextInt(41), aZ - 8 + aRandom.nextInt(24));
            	if (sGeneratedOres[10])
            		for (int i = 0; i < 2; i++)
            			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],10, 4, true, Blocks.END_STONE).generate(aWorld, aRandom, aX - 8 + aRandom.nextInt(24), tPosY+aRandom.nextInt(41), aZ - 8 + aRandom.nextInt(24));
             	if (sGeneratedOres[11])
            		for (int i = 0; i < 7; i++)
            			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],11, 8, true, Blocks.END_STONE).generate(aWorld, aRandom, aX - 8 + aRandom.nextInt(24), tPosY+aRandom.nextInt(41), aZ - 8 + aRandom.nextInt(24));
             	if (sGeneratedOres[12])
            		for (int i = 0; i <12; i++)
            			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],12,16, true, Blocks.END_STONE).generate(aWorld, aRandom, aX - 8 + aRandom.nextInt(24), tPosY+aRandom.nextInt(41), aZ - 8 + aRandom.nextInt(24));
    		}
    		for (int i = 0; i < 5; i++)
    			new GT_MinableOreGenerator(Blocks.END_STONE, 0, 30+aRandom.nextInt(31), true, Blocks.AIR).generate(aWorld, aRandom, aX + aRandom.nextInt(16), tPosY+aRandom.nextInt(51)-25, aZ + aRandom.nextInt(16));
    		if (sGeneratedOres[9])
        		for (int i = 0; i < 5; i++)
        			new GT_MinableOreGenerator(GregTech_API.sBlockList[2], 9,12, true, Blocks.END_STONE).generate(aWorld, aRandom, aX - 8 + aRandom.nextInt(24), tPosY+aRandom.nextInt(41)-20, aZ - 8 + aRandom.nextInt(24));
        	if (sGeneratedOres[10])
        		for (int i = 0; i < 1; i++)
        			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],10, 4, true, Blocks.END_STONE).generate(aWorld, aRandom, aX - 8 + aRandom.nextInt(24), tPosY+aRandom.nextInt(41)-20, aZ - 8 + aRandom.nextInt(24));
         	if (sGeneratedOres[11])
        		for (int i = 0; i < 3; i++)
        			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],11, 8, true, Blocks.END_STONE).generate(aWorld, aRandom, aX - 8 + aRandom.nextInt(24), tPosY+aRandom.nextInt(41)-20, aZ - 8 + aRandom.nextInt(24));
    	}
    	if (sGeneratedOres[9])
    		for (int i = 0; i < 4; i++)
    			new GT_MinableOreGenerator(GregTech_API.sBlockList[2], 9,16, false, Blocks.END_STONE).generate(aWorld, aRandom, aX + aRandom.nextInt(16), aRandom.nextInt(128), aZ + aRandom.nextInt(16));
    	if (sGeneratedOres[10])
    		for (int i = 0; i < 1; i++)
    			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],10, 4, false, Blocks.END_STONE).generate(aWorld, aRandom, aX + aRandom.nextInt(16), aRandom.nextInt(128), aZ + aRandom.nextInt(16));
    	if (sGeneratedOres[11])
    		for (int i = 0; i < 5; i++)
    			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],11, 8, false, Blocks.END_STONE).generate(aWorld, aRandom, aX + aRandom.nextInt(16), aRandom.nextInt(128), aZ + aRandom.nextInt(16));
    	if (sGeneratedOres[12])
    		for (int i = 0; i < 8; i++)
    			new GT_MinableOreGenerator(GregTech_API.sBlockList[2],12,16, false, Blocks.END_STONE).generate(aWorld, aRandom, aX + aRandom.nextInt(16), aRandom.nextInt(128), aZ + aRandom.nextInt(16));
    }
}