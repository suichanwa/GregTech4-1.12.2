package gregtechmod.common;

import gregtechmod.GT_Mod;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.common.render.GT_Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class GT_Client extends GT_Proxy {
	public static GT_Renderer mRenderer;

	@Override
	public boolean isClientSide() {
		return true;
	}

	@Override
	public boolean registerRenderers() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mRenderer == null && mc != null && mc.getRenderManager() != null) {
			mRenderer = new GT_Renderer();
		}
		return mRenderer != null;
	}
	
	@Override
	public EntityPlayer getThePlayer() {
		try {
			return Minecraft.getMinecraft().player;
		} catch (Throwable e) {
			return null;
		}
	}
	
	@Override
	public int addArmor(String aPrefix) {
		try {
			return 0;
		} catch(Throwable e) {}
		return 0;
	}
	
	@Override
    public void doSonictronSound(ItemStack aStack, World aWorld, double aX, double aY, double aZ) {
    	float tFloat = 1.0F;
    	String tString = "note.harp";
    	
    	if (aStack == null) return;
    		
	    for (int i = 0; i < GT_Mod.mSoundItems.size(); i++) {
	    	if (GT_Utility.areStacksEqual(GT_Mod.mSoundItems.get(i), aStack)) {
	    		tString = GT_Mod.mSoundNames.get(i);
	    		break;
	    	}
	    }
    	
    	if (tString.startsWith("random.explode")) {
    		if (aStack.getCount()==3) {
    			tString = "random.fuse";
    		} else if (aStack.getCount()==2) {
    			tString = "random.old_explode";
    		}
    	}

    	if (tString.startsWith("streaming.")) {
    		switch (aStack.getCount()) {
    		case  1:
    			tString += "13";
    			break;
    		case  2:
    			tString += "cat";
    			break;
    		case  3:
    			tString += "blocks";
    			break;
    		case  4:
    			tString += "chirp";
    			break;
    		case  5:
    			tString += "far";
    			break;
    		case  6:
    			tString += "mall";
    			break;
    		case  7:
    			tString += "mellohi";
    			break;
    		case  8:
    			tString += "stal";
    			break;
    		case  9:
    			tString += "strad";
    			break;
    		case 10:
    			tString += "ward";
    			break;
    		case 11:
    			tString += "11";
    			break;
    		case 12:
    			tString += "wait";
    			break;
    		default:
    			tString += "wherearewenow";
    			break;
    		}
    	}
    	
    	if (tString.startsWith("note.")) {
    		tFloat = (float)Math.pow(2.0D, (double)(aStack.getCount() - 13) / 12.0D);
    	}
    	
    	if (tString.startsWith("streaming.")) {
    		net.minecraft.util.SoundEvent record = net.minecraft.util.SoundEvent.REGISTRY.getObject(new net.minecraft.util.ResourceLocation("record." + tString.substring(10)));
    		if (record != null) aWorld.playRecord(new net.minecraft.util.math.BlockPos((int)aX, (int)aY, (int)aZ), record);
    	} else {
    		String mapped = tString;
    		if (mapped.startsWith("note.")) mapped = "block." + mapped;
    		else if (mapped.equals("random.explode") || mapped.equals("random.old_explode")) mapped = "entity.generic.explode";
    		else if (mapped.equals("random.fuse")) mapped = "entity.tnt.primed";
    		net.minecraft.util.SoundEvent sound = net.minecraft.util.SoundEvent.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(mapped));
    		if (sound != null) aWorld.playSound(aX, aY, aZ, sound, net.minecraft.util.SoundCategory.BLOCKS, 3.0F, tFloat, false);
    	}
    }
}
