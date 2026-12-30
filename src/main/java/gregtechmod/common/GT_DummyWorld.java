package gregtechmod.common;

import java.io.File;

import gregtechmod.api.GregTech_API;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;

/**
 * Fake world used while recipes ask whether a block can see the sky.
 * The 16..32 square at y=64 is grass. setBlock only records the last stack.
 */
public class GT_DummyWorld extends World {
	public GT_IteratorRandom mRandom = new GT_IteratorRandom();
	public ItemStack mLastSetBlock = null;

	private static final ISaveHandler SAVE = new ISaveHandler() {
		@Override public WorldInfo loadWorldInfo() { return null; }
		@Override public void checkSessionLock() {}
		@Override public IChunkLoader getChunkLoader(WorldProvider provider) { return null; }
		@Override public void saveWorldInfoWithPlayer(WorldInfo info, NBTTagCompound tag) {}
		@Override public void saveWorldInfo(WorldInfo info) {}
		@Override public IPlayerFileData getPlayerNBTManager() { return null; }
		@Override public void flush() {}
		@Override public File getWorldDirectory() { return null; }
		@Override public File getMapFileFromName(String name) { return null; }
		@Override public TemplateManager getStructureTemplateManager() { return null; }
	};

	public GT_DummyWorld() {
		super(SAVE, new WorldInfo(new NBTTagCompound()), new WorldProvider() {
			@Override public DimensionType getDimensionType() { return DimensionType.OVERWORLD; }
		}, new Profiler(), true);
		try {
			java.lang.reflect.Field randField = net.minecraft.world.World.class.getDeclaredField("rand");
			randField.setAccessible(true);
			randField.set(this, mRandom);
		} catch (Throwable ignored) {}
	}

	@Override
	protected IChunkProvider createChunkProvider() {
		return new GT_DummyChunkProvider();
	}

	@Override
	protected boolean isChunkLoaded(int x, int z, boolean allowEmpty) {
		return true;
	}

	@Override
	public IBlockState getBlockState(BlockPos pos) {
		if (pos.getX() >= 16 && pos.getZ() >= 16 && pos.getX() < 32 && pos.getZ() < 32 && pos.getY() == 64) {
			return Blocks.GRASS.getDefaultState();
		}
		return Blocks.AIR.getDefaultState();
	}

	@Override
	public boolean setBlockState(BlockPos pos, IBlockState state, int flags) {
		if (state != null) {
			mLastSetBlock = new ItemStack(state.getBlock(), 1, state.getBlock().getMetaFromState(state));
		}
		return true;
	}

	@Override
	public Biome getBiome(BlockPos pos) {
		if (pos.getX() >= 16 && pos.getZ() >= 16 && pos.getX() < 32 && pos.getZ() < 32) {
			return Biomes.PLAINS;
		}
		return Biomes.OCEAN;
	}

	@Override
	public boolean canSeeSky(BlockPos pos) {
		if (pos.getX() >= 16 && pos.getZ() >= 16 && pos.getX() < 32 && pos.getZ() < 32) {
			return pos.getY() > 64;
		}
		return true;
	}

	private static class GT_DummyChunkProvider implements IChunkProvider {
		@Override
		public Chunk getLoadedChunk(int x, int z) {
			return provideChunk(x, z);
		}

		@Override
		public Chunk provideChunk(int x, int z) {
			return new EmptyChunk(GregTech_API.sDummyWorld, x, z);
		}

		@Override
		public boolean tick() {
			return false;
		}

		@Override
		public String makeString() {
			return "GT_DummyChunkProvider";
		}

		@Override
		public boolean isChunkGeneratedAt(int x, int z) {
			return true;
		}
	}
}
