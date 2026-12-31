package gregtechmod.common.gui;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.gui.GT_GUIContainerMetaTile_Machine;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.common.containers.GT_Container_BronzeBoiler;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;

public class GT_GUIContainer_BronzeBoiler extends GT_GUIContainerMetaTile_Machine {
	
    public GT_GUIContainer_BronzeBoiler(InventoryPlayer aInventoryPlayer, IGregTechTileEntity aTileEntity) {
        super(new GT_Container_BronzeBoiler(aInventoryPlayer, aTileEntity), GregTech_API.GUI_PATH + "BronzeBoiler.png");
    }
    
    @Override
    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
        fontRenderer.drawString(I18n.format("metatileentity.GT_BronzeBoiler.name"), 8,  4, 4210752);
    }
    
    @Override
    protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3) {
    	super.drawGuiContainerBackgroundLayer(par1, par2, par3);
        int x = (width - xSize) / 2;
        int y = (height - ySize) / 2;
        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);
        
        if (mContainer != null) {
        	int tScale;
        	tScale = ((GT_Container_BronzeBoiler)mContainer).mSteamAmount.get();
        	if (tScale > 0) drawTexturedModalRect(x + 70, y + 25 + 54-tScale, 194, 54-tScale, 10, tScale);
        	tScale = ((GT_Container_BronzeBoiler)mContainer).mWaterAmount.get();
        	if (tScale > 0) drawTexturedModalRect(x + 83, y + 25 + 54-tScale, 204, 54-tScale, 10, tScale);
        	tScale = ((GT_Container_BronzeBoiler)mContainer).mTemperature.get();
        	if (tScale > 0) drawTexturedModalRect(x + 96, y + 25 + 54-tScale, 214, 54-tScale, 10, tScale);
        	tScale = ((GT_Container_BronzeBoiler)mContainer).mProcessingEnergy.get();
        	if (tScale > 0) drawTexturedModalRect(x +117, y + 44 + 14-tScale, 177, 14-tScale, 15, tScale+1);
        }
    }

    @Override
    protected void drawTooltips(int posX, int posY) {
        super.drawTooltips(posX, posY);
        if (mContainer instanceof GT_Container_BronzeBoiler) {
            GT_Container_BronzeBoiler c = (GT_Container_BronzeBoiler) mContainer;
            drawBoilerTooltips(this, posX, posY, c.mSteamAmount.get(), 16000, c.mWaterAmount.get(), 16000, c.mTemperature.get(), 500, c.mProcessingEnergy.get());
        }
    }

    public static void drawBoilerTooltips(GT_GUIContainerMetaTile_Machine gui, int posX, int posY,
            int steamPx, int steamMaxMb, int waterPx, int waterMaxMb, int tempPx, int tempMaxC, int fuelPx) {
        int rx = posX - gui.getGuiLeft();
        int ry = posY - gui.getGuiTop();
        java.util.List<String> tip = null;
        if (rx >= 70 && rx < 80 && ry >= 25 && ry < 79) {
            int pct = Math.min(100, Math.max(0, (steamPx * 100) / 54));
            int mb = (int) Math.round((steamPx * (double) steamMaxMb) / 54.0D);
            tip = java.util.Collections.singletonList(I18n.format("gui.gt.tooltip.boiler.steam", mb, steamMaxMb, pct));
        } else if (rx >= 83 && rx < 93 && ry >= 25 && ry < 79) {
            int pct = Math.min(100, Math.max(0, (waterPx * 100) / 54));
            int mb = (int) Math.round((waterPx * (double) waterMaxMb) / 54.0D);
            tip = java.util.Collections.singletonList(I18n.format("gui.gt.tooltip.boiler.water", mb, waterMaxMb, pct));
        } else if (rx >= 96 && rx < 106 && ry >= 25 && ry < 79) {
            int pct = Math.min(100, Math.max(0, (tempPx * 100) / 54));
            int c = Math.max(20, (int) Math.round((tempPx * (double) tempMaxC) / 54.0D));
            tip = java.util.Collections.singletonList(I18n.format("gui.gt.tooltip.boiler.temperature", c, tempMaxC, pct));
        } else if (rx >= 117 && rx < 132 && ry >= 44 && ry < 59) {
            int pct = Math.min(100, Math.max(0, (fuelPx * 100) / 14));
            tip = java.util.Collections.singletonList(I18n.format("gui.gt.tooltip.boiler.fuel", pct));
        }
        if (tip != null) gui.drawHoveringText(tip, posX, posY);
    }
}
