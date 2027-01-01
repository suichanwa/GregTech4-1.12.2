package gregtechmod.integration.waila;

import java.util.List;
import java.util.Locale;

import gregtechmod.api.interfaces.IMetaTileEntity;
import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.common.tileentities.machines.steam.GT_MetaTileEntity_Boiler_Bronze;
import gregtechmod.common.tileentities.machines.steam.GT_MetaTileEntity_Boiler_Steel;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

/**
 * Optional Hwyla / Waila / Jade tooltip provider showing steam, water, and
 * temperature for GT4 steam machines and coal boilers.
 */
public final class GT_WailaPlugin implements IWailaDataProvider {
    private static final String KEY_STEAM = "gt_waila_steam";
    private static final String KEY_STEAM_MAX = "gt_waila_steam_max";
    private static final String KEY_WATER = "gt_waila_water";
    private static final String KEY_WATER_MAX = "gt_waila_water_max";
    private static final String KEY_TEMP = "gt_waila_temp";

    private GT_WailaPlugin() {}

    public static void register(IWailaRegistrar registrar) {
        GT_WailaPlugin provider = new GT_WailaPlugin();
        registrar.registerBodyProvider(provider, BaseMetaTileEntity.class);
        registrar.registerNBTProvider(provider, BaseMetaTileEntity.class);
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, BlockPos pos) {
        if (!(te instanceof BaseMetaTileEntity)) return tag;
        BaseMetaTileEntity bmte = (BaseMetaTileEntity) te;
        IMetaTileEntity mte = bmte.getMetaTileEntity();
        if (mte == null) return tag;

        if (mte instanceof GT_MetaTileEntity_Boiler_Bronze) {
            GT_MetaTileEntity_Boiler_Bronze b = (GT_MetaTileEntity_Boiler_Bronze) mte;
            tag.setInteger(KEY_STEAM, b.mSteam == null ? 0 : b.mSteam.amount);
            tag.setInteger(KEY_STEAM_MAX, 16000);
            FluidStack water = b.getFluid();
            tag.setInteger(KEY_WATER, water == null ? 0 : water.amount);
            tag.setInteger(KEY_WATER_MAX, b.getCapacity());
            tag.setInteger(KEY_TEMP, b.mTemperature);
        } else if (mte instanceof GT_MetaTileEntity_Boiler_Steel) {
            GT_MetaTileEntity_Boiler_Steel b = (GT_MetaTileEntity_Boiler_Steel) mte;
            tag.setInteger(KEY_STEAM, b.mSteam == null ? 0 : b.mSteam.amount);
            tag.setInteger(KEY_STEAM_MAX, 32000);
            FluidStack water = b.getFluid();
            tag.setInteger(KEY_WATER, water == null ? 0 : water.amount);
            tag.setInteger(KEY_WATER_MAX, b.getCapacity());
            tag.setInteger(KEY_TEMP, b.mTemperature);
        } else if (bmte.getSteamCapacity() > 0 && (bmte.hasSteamEngineUpgrade() || bmte.getStoredSteam() > 0)) {
            tag.setInteger(KEY_STEAM, bmte.getStoredSteam());
            tag.setInteger(KEY_STEAM_MAX, bmte.getSteamCapacity());
        }
        return tag;
    }

    @Override
    public List<String> getWailaBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        NBTTagCompound tag = accessor.getNBTData();
        if (tag == null) return currenttip;
        if (tag.hasKey(KEY_STEAM_MAX)) {
            int cur = tag.getInteger(KEY_STEAM);
            int max = tag.getInteger(KEY_STEAM_MAX);
            currenttip.add(String.format(Locale.US, "Steam: %,d / %,d mB", cur, max));
        }
        if (tag.hasKey(KEY_WATER_MAX)) {
            int cur = tag.getInteger(KEY_WATER);
            int max = tag.getInteger(KEY_WATER_MAX);
            currenttip.add(String.format(Locale.US, "Water: %,d / %,d mB", cur, max));
        }
        if (tag.hasKey(KEY_TEMP)) {
            currenttip.add(String.format(Locale.US, "Temp: %d C", tag.getInteger(KEY_TEMP)));
        }
        return currenttip;
    }
}
