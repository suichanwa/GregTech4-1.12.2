package gregtechmod.common.gui;

import java.util.Collections;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.gui.GT_GUIContainerMetaTile_Machine;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.common.containers.GT_Container_DistillationTower;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class GT_GUIContainer_DistillationTower extends GT_GUIContainerMetaTile_Machine {

	private static final int TANK_CAPACITY = 64_000;
	private static final int[][] TANKS = {
		{ 40, 16, 16, 60 },
		{ 119, 25, 10, 34 },
		{ 131, 25, 10, 34 },
		{ 143, 25, 10, 34 },
		{ 155, 25, 10, 34 }
	};
	
    public GT_GUIContainer_DistillationTower(InventoryPlayer aInventoryPlayer, IGregTechTileEntity aTileEntity) {
        super(new GT_Container_DistillationTower(aInventoryPlayer, aTileEntity), GregTech_API.GUI_PATH + "DistillationTower.png");
    }
    
    @Override
    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
    	fontRenderer.drawSplitString(I18n.format("metatileentity.GT_DistillationTower.name"), 116, 4, 58, 4210752);
        if (!((GT_Container_DistillationTower)mContainer).mMachine.get())
        	fontRenderer.drawSplitString(I18n.format("metatileentity.status.multiblock.incomplete"), 116, 61, 56, 0xF00000);
        else if (((mContainer).mDisplayErrorCode.get() & 1) != 0)
        	fontRenderer.drawSplitString(I18n.format("metatileentity.NOT_ENOUGH_ENERGY"), 116, 61, 56, 4210752);
    }
    
    @Override
    protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3) {
    	super.drawGuiContainerBackgroundLayer(par1, par2, par3);
        int x = (width - xSize) / 2;
        int y = (height - ySize) / 2;
        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);
        
        if (mContainer instanceof GT_Container_DistillationTower) {
        	GT_Container_DistillationTower cont = (GT_Container_DistillationTower)mContainer;
        	if (cont.mMaxProgressTime.get() > 0 && cont.mProgressTime.get() > 0) {
        		int tScale = Math.max(0, Math.min(72, 1 + (cont.mProgressTime.get() * 72) / cont.mMaxProgressTime.get()));
        		drawTexturedModalRect(x + 80, y + 76-tScale, 176, 76-tScale, 16, tScale);
        	}
        	String[] names = cont.mFluidNames.get();
        	Integer[] amounts = cont.mFluidAmounts.get();
        	for (int i = 0; i < TANKS.length; i++) {
        		int tx = x + TANKS[i][0];
        		int ty = y + TANKS[i][1];
        		int tw = TANKS[i][2];
        		int th = TANKS[i][3];
        		Gui.drawRect(tx - 1, ty - 1, tx + tw + 1, ty + th + 1, 0xFF373737);
        		Gui.drawRect(tx, ty, tx + tw, ty + th, 0xFF222222);
        		String name = (names != null && i < names.length) ? names[i] : "";
        		int amt = (amounts != null && i < amounts.length && amounts[i] != null) ? amounts[i] : 0;
        		if (amt > 0 && name != null && !name.isEmpty()) {
        			Fluid fluid = FluidRegistry.getFluid(name);
        			if (fluid != null) {
        				int fillH = Math.max(1, Math.min(th, (int) Math.round((amt * (double) th) / TANK_CAPACITY)));
        				drawFluidBar(fluid, tx, ty + th - fillH, tw, fillH);
        			}
        		}
        	}
        }
    }

    private void drawFluidBar(Fluid fluid, int x, int y, int w, int h) {
    	TextureAtlasSprite sprite = fluid.getStill() != null ? mc.getTextureMapBlocks().getAtlasSprite(fluid.getStill().toString()) : null;
    	if (sprite == null) {
    		int c = fluid.getColor();
    		if ((c & 0xFF000000) == 0) c |= 0xFF000000;
    		Gui.drawRect(x, y, x + w, y + h, c);
    		return;
    	}
    	int color = fluid.getColor();
    	float r = ((color >> 16) & 0xFF) / 255.0F;
    	float g = ((color >> 8) & 0xFF) / 255.0F;
    	float b = (color & 0xFF) / 255.0F;
    	GlStateManager.color(r, g, b, 1.0F);
    	mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    	for (int dy = 0; dy < h; dy += 16) {
    		int sh = Math.min(16, h - dy);
    		drawTexturedModalRect(x, y + dy, sprite, w, sh);
    	}
    	GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected void drawTooltips(int posX, int posY) {
    	super.drawTooltips(posX, posY);
    	if (!(mContainer instanceof GT_Container_DistillationTower)) return;
    	GT_Container_DistillationTower cont = (GT_Container_DistillationTower)mContainer;
    	String[] names = cont.mFluidNames.get();
    	Integer[] amounts = cont.mFluidAmounts.get();
    	for (int i = 0; i < TANKS.length; i++) {
    		if (isPointInRegion(TANKS[i][0], TANKS[i][1], TANKS[i][2], TANKS[i][3], posX, posY)) {
    			String label = i == 0 ? "Input: " : ("Output " + i + ": ");
    			String name = (names != null && i < names.length) ? names[i] : "";
    			int amt = (amounts != null && i < amounts.length && amounts[i] != null) ? amounts[i] : 0;
    			String text;
    			if (amt > 0 && name != null && !name.isEmpty()) {
    				Fluid fluid = FluidRegistry.getFluid(name);
    				String fname = fluid != null ? fluid.getLocalizedName(new FluidStack(fluid, amt)) : name;
    				text = label + fname + " (" + amt + " / " + TANK_CAPACITY + " mB)";
    			} else {
    				text = label + "Empty (0 / " + TANK_CAPACITY + " mB)";
    			}
    			drawHoveringText(Collections.singletonList(text), posX, posY);
    			return;
    		}
    	}
    }
}
