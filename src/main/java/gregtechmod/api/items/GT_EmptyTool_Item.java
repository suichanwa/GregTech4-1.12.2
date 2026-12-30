package gregtechmod.api.items;

import gregtechmod.api.GregTech_API;
import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class GT_EmptyTool_Item extends GT_Tool_Item {
	public GT_EmptyTool_Item(String aUnlocalized, int aMaxDamage, int aChargedGTID) {
		super(aUnlocalized, "item.tool.discharged.tooltip", aMaxDamage, 0, false, aChargedGTID, -1);
		try {
			Class.forName("codechicken.nei.api.API");
			codechicken.nei.api.API.hideItem(new ItemStack(this, 1, OreDictionary.WILDCARD_VALUE));
		} catch(Throwable e) {/*Do nothing*/}
	}
	
	@Override
    public boolean hasContainerItem() {
        return false;
    }
	
	@SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister aIconRegister) {}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamage(int aMetaData) {
		if (mChargedGTID >= 0 && mChargedGTID < GregTech_API.sItemList.length && GregTech_API.sItemList[mChargedGTID] instanceof GT_Generic_Item) {
			return ((GT_Generic_Item) GregTech_API.sItemList[mChargedGTID]).getIconFromDamage(0);
		}
		return mIcon;
	}
}