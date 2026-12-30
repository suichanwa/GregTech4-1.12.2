package gregtechmod.common.tileentities.energy.production;

import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.metatileentity.MetaTileEntity;
import gregtechmod.api.metatileentity.implementations.GT_MetaTileEntity_BasicGenerator;
import gregtechmod.api.recipe.RecipeMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class GT_MetaTileEntity_MagicEnergyConverter extends GT_MetaTileEntity_BasicGenerator {

	public GT_MetaTileEntity_MagicEnergyConverter(int aID, String aName, RecipeMap<?> recipeMap, int efficiency) {
		super(aID, aName, recipeMap, efficiency);
	}

	public GT_MetaTileEntity_MagicEnergyConverter(RecipeMap<?> recipeMap, int efficiency) {
		super(recipeMap, efficiency);
	}

	@Override public boolean isFacingValid(byte aFacing) {return true;}
	@Override public int maxEUOutput() {return this.getBaseMetaTileEntity().isAllowedToWork() ? 24 : 0;}
	@Override public void onRightclick(EntityPlayer aPlayer) {this.getBaseMetaTileEntity().openGUI(aPlayer, 125);}
	
	@Override
	public MetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
		return new GT_MetaTileEntity_MagicEnergyConverter(recipeLogic.recipeMap, efficiency);
	}

	@Override
	public int getTextureIndex(byte aSide, byte aFacing, boolean aActive, boolean aRedstone) {
		return aSide == aFacing ? (aActive ? 86 : 83) : 90;
	}

	@Override
	public String getDescription() {
		return "metatileentity.GT_MagicConverter.tooltip";
	}
    
    @Override
	public void onExplosion() {
	   	try {
	   		TileEntity te = (TileEntity) this.getBaseMetaTileEntity();
    		World tWorld = this.getBaseMetaTileEntity().getWorld();
    		int iterations = getBaseMetaTileEntity().getRandomNumber(200) + 100;
			int x = 0;
			int z = 0;
			int y = 0;
			for (int i = 0; i < iterations; i++) {
				x = te.getPos().getX() + tWorld.rand.nextInt(16) - tWorld.rand.nextInt(16);
				z = te.getPos().getZ() + tWorld.rand.nextInt(16) - tWorld.rand.nextInt(16);
				final Biome bg = tWorld.getBiome(new net.minecraft.util.math.BlockPos(x, 0, z));
				if (net.minecraft.world.biome.Biome.getIdForBiome(bg) != net.minecraft.world.biome.Biome.getIdForBiome(thaumcraft.common.lib.world.ThaumcraftWorldGenerator.biomeTaint)) {
					thaumcraft.common.lib.utils.Utils.setBiomeAt(tWorld, x, z, thaumcraft.common.lib.world.ThaumcraftWorldGenerator.biomeTaint);
					
				}
				if (tWorld.rand.nextBoolean()) {
					x = te.getPos().getX() + tWorld.rand.nextInt(10) - tWorld.rand.nextInt(10);
					z = te.getPos().getZ() + tWorld.rand.nextInt(10) - tWorld.rand.nextInt(10);
					y = te.getPos().getY() + tWorld.rand.nextInt(5) - tWorld.rand.nextInt(5);
					if (thaumcraft.common.blocks.BlockTaintFibres.spreadFibres(tWorld, x, y, z)) {
					}
				}
			}
		} catch(Throwable e) {}
    }
}
