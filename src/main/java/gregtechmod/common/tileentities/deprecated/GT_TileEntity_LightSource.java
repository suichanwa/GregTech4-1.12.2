package gregtechmod.common.tileentities.deprecated;

import java.util.Iterator;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class GT_TileEntity_LightSource extends TileEntity implements net.minecraft.util.ITickable {
	private int mTickTimer = 0;
	public int xCoord, yCoord, zCoord;

	@Override
	public void setPos(BlockPos pos) {
		super.setPos(pos);
		if (pos != null) {
			xCoord = pos.getX();
			yCoord = pos.getY();
			zCoord = pos.getZ();
		}
	}
	
    public GT_TileEntity_LightSource() {}
    
	@Override
	public void update() {
    	if (world.isRemote) return;
    	@SuppressWarnings("unchecked")
    	Iterator<EntityPlayer> tIterator = world.playerEntities.iterator();
    	
    	boolean temp = true;
    	
    	if (++mTickTimer%20==0) {
    		while (tIterator.hasNext() && temp) {
    			EntityPlayer tPlayer = tIterator.next();
    			if (MathHelper.floor(tPlayer.posX  )==xCoord&&
    				MathHelper.floor(tPlayer.posY+1)==yCoord&&
    				MathHelper.floor(tPlayer.posZ  )==zCoord)
    				temp = false;
    		}
    		if (temp) world.setBlockToAir(new net.minecraft.util.math.BlockPos(xCoord, yCoord, zCoord));
    	}
    }
}
