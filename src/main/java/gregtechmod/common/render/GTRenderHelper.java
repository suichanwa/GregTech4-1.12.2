package gregtechmod.common.render;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

/**
 * Helper class for rendering
 * 
 * DO Not forget to use glPushAttrib and glPushMatrix, and pop it at the end!
 * 
 * @author TheDarkDnKTv
 */
@SideOnly(Side.CLIENT)
public class GTRenderHelper {
	
	public static final Minecraft mc;
	public static final Tessellator tess;
	
	static {
		mc =  Minecraft.getMinecraft();
		tess = Tessellator.getInstance();
	}
	
	public static void drawStackAmount(int posX, int posY, int color, String str) {
		GlStateManager.disableLighting();
		GlStateManager.disableDepth();
		GlStateManager.disableBlend();
		mc.fontRenderer.drawStringWithShadow(str, posX + 19 - 2 - mc.fontRenderer.getStringWidth(str), posY + 6 + 3, color);
		GlStateManager.enableDepth();
		GlStateManager.enableLighting();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
	}
	
	public static void drawSlotDim(double posX, double posY, double zIndex, double width, double height) {
		GlStateManager.disableLighting();
		GlStateManager.disableTexture2D();
		GlStateManager.disableAlpha();
		GlStateManager.enableBlend();
		GlStateManager.colorMask(true, true, true, false);
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
		buf.begin(GL11.GL_QUADS, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_COLOR);
		addQuad(posX, posY, zIndex, width, height, 1.0F, 1.0F, 1.0F, 128 / 255.0F);
		tess.draw();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.colorMask(true, true, true, true);
		GlStateManager.disableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.enableTexture2D();
		GlStateManager.enableLighting();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
	}
	
	public static void bindTexture(ResourceLocation res) {
		mc.renderEngine.bindTexture(res);
	}
	
	public static void drawQuad(double posX, double posY, double zIndex, double width, double height) {
		net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
		buf.begin(GL11.GL_QUADS, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION);
		addQuad(posX, posY, zIndex, width, height);
		tess.draw();
	}
	
	public static void drawQuad(double posX, double posY, double zIndex, IIcon icon) {
		net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
		buf.begin(GL11.GL_QUADS, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
		addQuadWithUV(posX, posY, zIndex, icon);
		tess.draw();
	}
	
	public static void drawQuad(double posX, double posY, double zIndex, double width, double height, double minU, double maxU, double minV, double maxV) {
		net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
		buf.begin(GL11.GL_QUADS, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
		addQuadWithUV(posX, posY, zIndex, width, height, minU, maxU, minV, maxV);
		tess.draw();
	}
	
	public static void addQuad(double posX, double posY, double zIndex, double width, double height) {
        addQuad(posX, posY, zIndex, width, height, 1F, 1F, 1F, 1F);
	}

	public static void addQuad(double posX, double posY, double zIndex, double width, double height, float r, float g, float b, float a) {
        net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
        buf.pos(posX + width, posY, zIndex).color(r, g, b, a).endVertex();
        buf.pos(posX, posY, zIndex).color(r, g, b, a).endVertex();
        buf.pos(posX, posY + height, zIndex).color(r, g, b, a).endVertex();
        buf.pos(posX + width, posY + height, zIndex).color(r, g, b, a).endVertex();
	}
	
	public static void addQuadWithUV(double posX, double posY, double zIndex, IIcon icon) {
		addQuadWithUV(posX, posY, zIndex, icon.getIconWidth(), icon.getIconHeight(), icon.getMinU(), icon.getMaxU(), icon.getMinV(), icon.getMaxV());
	}
	
	public static void addQuadWithUV(double posX, double posY, double zIndex, double width, double height, double minU, double maxU, double minV, double maxV) {
		net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
		buf.pos(posX + width, posY, zIndex).tex(maxU, minV).endVertex();
		buf.pos(posX, posY, zIndex).tex(minU, minV).endVertex();
		buf.pos(posX, posY + height, zIndex).tex(minU, maxV).endVertex();
		buf.pos(posX + width, posY + height, zIndex).tex(maxU, maxV).endVertex();
	}
	
}
