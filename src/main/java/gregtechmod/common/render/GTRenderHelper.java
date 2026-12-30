package gregtechmod.common.render;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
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
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        mc.fontRenderer.drawStringWithShadow(str, posX + 19 - 2 - mc.fontRenderer.getStringWidth(str), posY + 6 + 3, color);
	}
	
	public static void drawSlotDim(double posX, double posY, double zIndex, double width, double height) {
		 GL11.glDisable(GL11.GL_LIGHTING);
         GL11.glDisable(GL11.GL_TEXTURE_2D);
         GL11.glDisable(GL11.GL_ALPHA_TEST);
         GL11.glEnable(GL11.GL_BLEND);
         GL11.glColorMask(true, true, true, false);
         OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
         GL11.glShadeModel(GL11.GL_SMOOTH);
         net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
         buf.begin(GL11.GL_QUADS, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_COLOR);
         addQuad(posX, posY, zIndex, 16, 16, 1.0F, 1.0F, 1.0F, 128 / 255.0F);
         tess.draw();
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
