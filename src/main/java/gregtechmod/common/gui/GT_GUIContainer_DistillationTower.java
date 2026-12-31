package gregtechmod.common.gui;

import java.util.Arrays;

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
import net.minecraft.inventory.Slot;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class GT_GUIContainer_DistillationTower extends GT_GUIContainerMetaTile_Machine {

	private static final int TANK_CAPACITY = 64_000;
	// Reuse existing GT4 Distillation Tower slots: { x, y, containerSlotIndex }
	// Matches HEI layout order (fluid input at 62,41; fluid outputs bottom-to-top).
	private static final int[][] FLUID_SLOTS = {
		{ 62, 41, 0 },
		{ 98, 59, 5 },
		{ 98, 41, 4 },
		{ 98, 23, 3 },
		{ 98,  5, 2 }
	};
	
    public GT_GUIContainer_DistillationTower(InventoryPlayer aInventoryPlayer, IGregTechTileEntity aTileEntity) {
        super(new GT_Container_DistillationTower(aInventoryPlayer, aTileEntity), GregTech_API.GUI_PATH + "DistillationTower.png");
    }
    
    @Override
    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
    	fontRenderer.drawSplitString(I18n.format("metatileentity.GT_DistillationTower.name"), 116, 4, 60, 4210752);
        if (!((GT_Container_DistillationTower)mContainer).mMachine.get())
        	fontRenderer.drawSplitString(I18n.format("metatileentity.status.multiblock.incomplete"), 116, 30, 60, 0xF00000);
        if (((mContainer).mDisplayErrorCode.get() & 1) != 0)
        	fontRenderer.drawSplitString(I18n.format("metatileentity.NOT_ENOUGH_ENERGY"), 116, 48, 60, 4210752);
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
        	for (int i = 0; i < FLUID_SLOTS.length; i++) {
        		String name = (names != null && i < names.length) ? names[i] : "";
        		int amt = (amounts != null && i < amounts.length && amounts[i] != null) ? amounts[i] : 0;
        		if (amt <= 0 || name == null || name.isEmpty()) continue;
        		int slotIdx = FLUID_SLOTS[i][2];
        		if (slotIdx < cont.inventorySlots.size()) {
        			Slot slot = cont.inventorySlots.get(slotIdx);
        			if (slot != null && slot.getHasStack()) continue;
        		}
        		Fluid fluid = FluidRegistry.getFluid(name);
        		if (fluid == null) continue;
        		int sx = x + FLUID_SLOTS[i][0];
        		int sy = y + FLUID_SLOTS[i][1];
        		int fillH = Math.max(2, Math.min(16, (int) Math.round((amt * 16.0D) / TANK_CAPACITY)));
        		drawFluidBar(fluid, sx, sy + 16 - fillH, 16, fillH);
        		drawTinyAmount(sx, sy, amt);
        	}
        }
    }

    private void drawFluidBar(Fluid fluid, int x, int y, int w, int h) {
    	TextureAtlasSprite sprite = fluid.getStill() != null ? mc.getTextureMapBlocks().getAtlasSprite(fluid.getStill().toString()) : null;
    	if (sprite == null) {
    		int c = fluid.getColor();
    		if ((c & 0xFF000000) == 0) c |= 0xFF000000;
    		Gui.drawRect(x, y, x + w, y + h, c);
    		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    		return;
    	}
    	int color = fluid.getColor();
    	float r = ((color >> 16) & 0xFF) / 255.0F;
    	float g = ((color >> 8) & 0xFF) / 255.0F;
    	float b = (color & 0xFF) / 255.0F;
    	GlStateManager.color(r, g, b, 1.0F);
    	mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    	drawTexturedModalRect(x, y, sprite, w, h);
    	GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawTinyAmount(int sx, int sy, int amt) {
    	String lbl = amt >= 1000 ? (amt / 1000) + "B" : amt + "m";
    	GlStateManager.pushMatrix();
    	GlStateManager.disableLighting();
    	GlStateManager.disableDepth();
    	GlStateManager.scale(0.65F, 0.65F, 1.0F);
    	int tx = (int) ((sx + 15) / 0.65F) - fontRenderer.getStringWidth(lbl);
    	int ty = (int) ((sy + 10) / 0.65F);
    	fontRenderer.drawStringWithShadow(lbl, tx, ty, 0xFFFFFF);
    	GlStateManager.enableDepth();
    	GlStateManager.enableLighting();
    	GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    	GlStateManager.popMatrix();
    }

    @Override
    protected void drawTooltips(int posX, int posY) {
    	super.drawTooltips(posX, posY);
    	if (!(mContainer instanceof GT_Container_DistillationTower)) return;
    	GT_Container_DistillationTower cont = (GT_Container_DistillationTower)mContainer;
    	String[] names = cont.mFluidNames.get();
    	Integer[] amounts = cont.mFluidAmounts.get();
    	for (int i = 0; i < FLUID_SLOTS.length; i++) {
    		if (!isPointInRegion(FLUID_SLOTS[i][0], FLUID_SLOTS[i][1], 16, 16, posX, posY)) continue;
    		String name = (names != null && i < names.length) ? names[i] : "";
    		int amt = (amounts != null && i < amounts.length && amounts[i] != null) ? amounts[i] : 0;
    		if (amt <= 0 || name == null || name.isEmpty()) return;
    		int slotIdx = FLUID_SLOTS[i][2];
    		if (slotIdx < cont.inventorySlots.size()) {
    			Slot slot = cont.inventorySlots.get(slotIdx);
    			if (slot != null && slot.getHasStack()) return;
    		}
    		Fluid fluid = FluidRegistry.getFluid(name);
    		String fname = fluid != null ? fluid.getLocalizedName(new FluidStack(fluid, amt)) : name;
    		drawHoveringText(Arrays.asList(fname, TextFormatting.GRAY + String.format("%,d / %,d mB", amt, TANK_CAPACITY)), posX, posY);
    		return;
    	}
    }
}
