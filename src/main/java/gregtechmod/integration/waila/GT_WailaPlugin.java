package gregtechmod.integration.waila;

import java.util.List;
import java.util.Locale;

import gregtechmod.api.interfaces.IMetaTileEntity;
import gregtechmod.api.metatileentity.BaseMetaPipeEntity;
import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.api.metatileentity.MetaTileEntity;
import gregtechmod.api.metatileentity.implementations.GT_MetaPipeEntity_Fluid;
import gregtechmod.api.metatileentity.implementations.GT_MetaTileEntity_BasicMachine_Bronze;
import gregtechmod.api.recipe.Recipe;
import gregtechmod.api.recipe.RecipeLogic;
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
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

/**
 * Optional Hwyla / Waila / Jade tooltip provider showing steam, water, temp,
 * EU, recipe progress, exhaust warnings, and fluid pipe contents.
 */
public final class GT_WailaPlugin implements IWailaDataProvider {
    private static final String KEY_STEAM = "gt_waila_steam";
    private static final String KEY_STEAM_MAX = "gt_waila_steam_max";
    private static final String KEY_WATER = "gt_waila_water";
    private static final String KEY_WATER_MAX = "gt_waila_water_max";
    private static final String KEY_TEMP = "gt_waila_temp";
    private static final String KEY_EU = "gt_waila_eu";
    private static final String KEY_EU_MAX = "gt_waila_eu_max";
    private static final String KEY_PROG = "gt_waila_prog";
    private static final String KEY_PROG_MAX = "gt_waila_prog_max";
    private static final String KEY_RECIPE = "gt_waila_recipe";
    private static final String KEY_EXHAUST_BLOCKED = "gt_waila_exhaust_blocked";
    private static final String KEY_PIPE_FLUID = "gt_waila_pipe_fluid";
    private static final String KEY_PIPE_AMT = "gt_waila_pipe_amt";
    private static final String KEY_PIPE_CAP = "gt_waila_pipe_cap";

    private GT_WailaPlugin() {}

    public static void register(IWailaRegistrar registrar) {
        GT_WailaPlugin provider = new GT_WailaPlugin();
        registrar.registerBodyProvider(provider, BaseMetaTileEntity.class);
        registrar.registerNBTProvider(provider, BaseMetaTileEntity.class);
        registrar.registerBodyProvider(provider, BaseMetaPipeEntity.class);
        registrar.registerNBTProvider(provider, BaseMetaPipeEntity.class);
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, BlockPos pos) {
        if (te instanceof BaseMetaPipeEntity) {
            IMetaTileEntity pmte = ((BaseMetaPipeEntity) te).getMetaTileEntity();
            if (pmte instanceof GT_MetaPipeEntity_Fluid) {
                GT_MetaPipeEntity_Fluid pipe = (GT_MetaPipeEntity_Fluid) pmte;
                FluidStack fs = pipe.mFluid;
                int amt = (fs == null || fs.amount <= 0) ? 0 : fs.amount;
                tag.setString(KEY_PIPE_FLUID, amt > 0 ? fs.getLocalizedName() : "Empty");
                tag.setInteger(KEY_PIPE_AMT, amt);
                tag.setInteger(KEY_PIPE_CAP, pipe.getCapacity());
            }
            return tag;
        }
        if (!(te instanceof BaseMetaTileEntity)) return tag;
        BaseMetaTileEntity bmte = (BaseMetaTileEntity) te;
        IMetaTileEntity mte = bmte.getMetaTileEntity();
        if (mte == null) return tag;

        if (mte instanceof GT_MetaTileEntity_Boiler_Bronze) {
            GT_MetaTileEntity_Boiler_Bronze b = (GT_MetaTileEntity_Boiler_Bronze) mte;
            tag.setInteger(KEY_STEAM, b.mSteam == null ? 0 : b.mSteam.amount);
            tag.setInteger(KEY_STEAM_MAX, 16000);
            FluidStack water = b.mFluid[0];
            tag.setInteger(KEY_WATER, water == null ? 0 : water.amount);
            tag.setInteger(KEY_WATER_MAX, b.getCapacity());
            tag.setInteger(KEY_TEMP, b.mTemperature);
        } else if (mte instanceof GT_MetaTileEntity_Boiler_Steel) {
            GT_MetaTileEntity_Boiler_Steel b = (GT_MetaTileEntity_Boiler_Steel) mte;
            tag.setInteger(KEY_STEAM, b.mSteam == null ? 0 : b.mSteam.amount);
            tag.setInteger(KEY_STEAM_MAX, 32000);
            FluidStack water = b.mFluid[0];
            tag.setInteger(KEY_WATER, water == null ? 0 : water.amount);
            tag.setInteger(KEY_WATER_MAX, b.getCapacity());
            tag.setInteger(KEY_TEMP, b.mTemperature);
        } else if (bmte.getSteamCapacity() > 0 && (bmte.hasSteamEngineUpgrade() || bmte.getStoredSteam() > 0)) {
            tag.setInteger(KEY_STEAM, bmte.getStoredSteam());
            tag.setInteger(KEY_STEAM_MAX, bmte.getSteamCapacity());
        }

        if (mte instanceof GT_MetaTileEntity_BasicMachine_Bronze && ((GT_MetaTileEntity_BasicMachine_Bronze) mte).isExhaustBlocked()) {
            tag.setBoolean(KEY_EXHAUST_BLOCKED, true);
        }

        if (mte instanceof MetaTileEntity && ((MetaTileEntity) mte).isElectric() && bmte.getEUCapacity() > 0) {
            tag.setInteger(KEY_EU, bmte.getStoredEU());
            tag.setInteger(KEY_EU_MAX, bmte.getEUCapacity());
        }

        if (mte instanceof MetaTileEntity) {
            RecipeLogic rl = ((MetaTileEntity) mte).getRecipeLogic();
            if (rl != null && rl.getMaxProgressTime() > 0 && rl.getProgressTime() > 0) {
                tag.setInteger(KEY_PROG, rl.getProgressTime());
                tag.setInteger(KEY_PROG_MAX, rl.getMaxProgressTime());
                String outName = describeActiveOutput(rl.getCurrentRecipe());
                if (outName != null) tag.setString(KEY_RECIPE, outName);
            }
        }
        return tag;
    }

    private static String describeActiveOutput(Recipe recipe) {
        if (recipe == null) return null;
        for (ItemStack out : recipe.getOutputs()) {
            if (out != null && !out.isEmpty()) return out.getDisplayName();
        }
        for (FluidStack fout : recipe.getFluidOutputs()) {
            if (fout != null && fout.amount > 0) return fout.getLocalizedName();
        }
        return null;
    }

    @Override
    public List<String> getWailaBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        NBTTagCompound tag = accessor.getNBTData();
        if (tag == null) return currenttip;
        if (tag.hasKey(KEY_PIPE_CAP)) {
            currenttip.add(String.format(Locale.US, "Fluid: %s (%,d / %,d mB)",
                tag.getString(KEY_PIPE_FLUID), tag.getInteger(KEY_PIPE_AMT), tag.getInteger(KEY_PIPE_CAP)));
        }
        if (tag.hasKey(KEY_STEAM_MAX)) {
            currenttip.add(String.format(Locale.US, "Steam: %,d / %,d mB", tag.getInteger(KEY_STEAM), tag.getInteger(KEY_STEAM_MAX)));
        }
        if (tag.hasKey(KEY_WATER_MAX)) {
            currenttip.add(String.format(Locale.US, "Water: %,d / %,d mB", tag.getInteger(KEY_WATER), tag.getInteger(KEY_WATER_MAX)));
        }
        if (tag.hasKey(KEY_TEMP)) {
            currenttip.add(String.format(Locale.US, "Temp: %d C", tag.getInteger(KEY_TEMP)));
        }
        if (tag.hasKey(KEY_EU_MAX)) {
            currenttip.add(String.format(Locale.US, "EU: %,d / %,d EU", tag.getInteger(KEY_EU), tag.getInteger(KEY_EU_MAX)));
        }
        if (tag.hasKey(KEY_PROG_MAX)) {
            int max = tag.getInteger(KEY_PROG_MAX);
            int pct = max > 0 ? Math.min(100, Math.max(0, (tag.getInteger(KEY_PROG) * 100) / max)) : 0;
            currenttip.add(String.format(Locale.US, "Progress: %d%%", pct));
            if (tag.hasKey(KEY_RECIPE)) {
                currenttip.add("Recipe: " + tag.getString(KEY_RECIPE));
            }
        }
        if (tag.getBoolean(KEY_EXHAUST_BLOCKED)) {
            currenttip.add(TextFormatting.RED + "Exhaust blocked!");
        }
        return currenttip;
    }
}
