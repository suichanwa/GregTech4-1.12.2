package gregtechmod.common.items;

import gregtechmod.api.items.GT_Generic_Item;
import ic2.api.reactor.IReactor;
import ic2.api.reactor.IReactorComponent;
import net.minecraft.item.ItemStack;

public class GT_NeutronReflector_Item extends GT_Generic_Item implements IReactorComponent {
	
    public GT_NeutronReflector_Item(String aName, int aMaxDamage) {
        super(aName, null);
        setMaxStackSize(64);
    	setMaxDamage(aMaxDamage);
    }

    @Override
    public boolean canBePlacedIn(ItemStack stack, IReactor reactor) {
        return true;
    }
    
	public void processChamber(ItemStack aStack, IReactor aReactor, int x, int y, boolean heatrun) {
		return;
	}
	
	public boolean acceptUraniumPulse(ItemStack aStack, IReactor aReactor, ItemStack pulsingStack, int x, int y, int pulseX, int pulseY, boolean heatrun) {
		if (aStack.getCount() > 1) return false;
		((IReactorComponent)pulsingStack.getItem()).acceptUraniumPulse(pulsingStack, aReactor, aStack, pulseX, pulseY, x, y, heatrun);
		if (getMaxDamage() > 0)
			if (aStack.getItemDamage() + 1 >= getMaxDamage())
				aReactor.setItemAt(x, y, null);
			else
				aStack.setItemDamage(aStack.getItemDamage() + 1);
		return true;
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
		return -1.0F;
	}
	
    public int alterHeat(ItemStack aStack, IReactor aReactor, int x, int y, int aHeat) {
        return aHeat;
    }
}
