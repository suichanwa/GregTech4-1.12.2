package gregtechmod.api.items;

import ic2.api.reactor.IReactor;
import ic2.api.reactor.IReactorComponent;
import net.minecraft.item.ItemStack;

public class GT_CoolantCellIC_Item extends GT_CoolantCell_Item implements IReactorComponent {
    public GT_CoolantCellIC_Item(String aUnlocalized, int aMaxStore) {
        super(aUnlocalized, aMaxStore);
    }

    @Override
    public boolean canBePlacedIn(ItemStack stack, IReactor reactor) {
        // IC2 2.8 calls this from isUsefulItem when the insert flag is set.
        // A warm cell must not go back into the reactor. A cold cell may.
        return getHeatStored(stack) <= 0;
    }
    
	public void processChamber(ItemStack aStack, IReactor aReactor, int x, int y, boolean aHeatRun) {}
	
	public boolean acceptUraniumPulse(ItemStack aStack, IReactor aReactor, ItemStack pulsingStack, int youX, int youY, int pulseX, int pulseY, boolean aHeatRun) {
		return false;
	}
	
	public boolean canStoreHeat(ItemStack aStack, IReactor aReactor, int x, int y) {
		return true;
	}
	
	public int getMaxHeat(ItemStack aStack, IReactor aReactor, int x, int y) {
		return heatStorage;
	}
	
	public int getCurrentHeat(ItemStack aStack, IReactor aReactor, int x, int y) {
		return getHeatOfStack(aStack);
	}
	
	public float influenceExplosion(ItemStack aStack, IReactor aReactor) {
		return 1.0F+heatStorage/30000.0F;
	}
	
    public int alterHeat(ItemStack aStack, IReactor aReactor, int x, int y, int aHeat) {
        int tHeat = getHeatOfStack(aStack);
        
        tHeat += aHeat;

        if (tHeat > heatStorage) {
            aReactor.setItemAt(x, y, (ItemStack)null);
            aHeat = heatStorage - tHeat + 1;
        } else {
            if (tHeat < 0) {
                aHeat = tHeat;
                tHeat = 0;
            } else {
                aHeat = 0;
            }
            setHeatForStack(aStack, tHeat);
        }
        
        return aHeat;
    }
}
