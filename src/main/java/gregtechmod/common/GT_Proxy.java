package gregtechmod.common;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;

/**
 * Phase 2 stand-in. The 1.7.10 client proxy pulls renderers, which are phase 6.
 * Dedicated servers must not resolve {@code net.minecraft.client.Minecraft} by name.
 */
public class GT_Proxy {
    public boolean isServerSide() {
        return FMLCommonHandler.instance().getSide().isServer();
    }

    public boolean isClientSide() {
        return FMLCommonHandler.instance().getSide().isClient();
    }

    public int addArmor(String aArmorPrefix) {
        return 0;
    }

    public boolean registerRenderers() {
        return false;
    }

    public void doSonictronSound(ItemStack aStack, World aWorld, double aX, double aY, double aZ) {
    }

    private static Method sGetMinecraft;
    private static Field sPlayerField;
    private static boolean sPlayerLookupDone;

    public EntityPlayer getThePlayer() {
        if (!isClientSide()) return null;
        try {
            if (!sPlayerLookupDone) {
                sPlayerLookupDone = true;
                Class<?> minecraft = Class.forName("net.minecraft.client.Minecraft");
                try {
                    sGetMinecraft = minecraft.getMethod("getMinecraft");
                } catch (NoSuchMethodException e) {
                    sGetMinecraft = minecraft.getMethod("func_71410_x");
                }
                try {
                    sPlayerField = minecraft.getField("player");
                } catch (NoSuchFieldException e) {
                    sPlayerField = minecraft.getField("field_71439_g");
                }
            }
            if (sGetMinecraft == null || sPlayerField == null) return null;
            Object client = sGetMinecraft.invoke(null);
            return client == null ? null : (EntityPlayer) sPlayerField.get(client);
        } catch (Throwable e) {
            return null;
        }
    }
}
