package gregtechmod.api.items;

import ic2.api.reactor.IReactor;
import ic2.api.reactor.IReactorComponent;
import net.minecraft.item.ItemStack;

public class GT_RadioactiveCellIC_Item extends GT_RadioactiveCell_Item implements IReactorComponent {
    public GT_RadioactiveCellIC_Item(String aUnlocalized, int aMaxDelay, int aCellcount, int aPulseRate, ItemStack aDepleted) {
        super(aUnlocalized, aMaxDelay, aCellcount, aPulseRate, aDepleted);
    }

    @Override
    public boolean canBePlacedIn(ItemStack stack, IReactor reactor) {
        return true;
    }
    
	public boolean acceptUraniumPulse(ItemStack aStack, IReactor aReactor, ItemStack pulsingStack, int youX, int youY, int pulseX, int pulseY, boolean aHeatRun) {
		if (aStack.getCount() != 1) return false;
		return aReactor.addOutput(1) > 0;
	}
	
	public boolean canStoreHeat(ItemStack aStack, IReactor aReactor, int x, int y) {
		return false;
	}
	
	public int getMaxHeat(ItemStack aStack, IReactor aReactor, int x, int y) {
		return 0;
	}
	
	public int getCurrentHeat(ItemStack aStack, IReactor aReactor, int x, int y) {
		return 0;
	}
	
	public float influenceExplosion(ItemStack aStack, IReactor aReactor) {
		return aStack.getCount() * cellCount * (pulserate>0?pulserate:1);
	}
	
    public int alterHeat(ItemStack aStack, IReactor aReactor, int x, int y, int aHeat) {
        return aHeat;
    }
	
	public void processChamber(ItemStack aStack, IReactor aReactor, int x, int y, boolean aHeatRun) {}
	
    protected class ItemStackCoord {
        public ItemStack stack;
        public int x;
        public int y;

        final GT_RadioactiveCell_Item mThis;

        public ItemStackCoord(GT_RadioactiveCell_Item var1, ItemStack var2, int var3, int var4) {
        	mThis = var1;
            stack = var2;
            x = var3;
            y = var4;
        }
    }
}