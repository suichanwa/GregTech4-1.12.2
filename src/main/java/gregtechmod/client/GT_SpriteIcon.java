package gregtechmod.client;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

/** 1.7 icon backed by a stitched 1.12 sprite. */
public final class GT_SpriteIcon implements IIcon {
	public final String name;
	public final ResourceLocation location;
	public final TextureAtlasSprite sprite;
	public final boolean filePresent;

	public GT_SpriteIcon(String name, ResourceLocation location, TextureAtlasSprite sprite, boolean filePresent) {
		this.name = name;
		this.location = location;
		this.sprite = sprite;
		this.filePresent = filePresent;
	}

	@Override public int getIconWidth() { return sprite == null ? 0 : sprite.getIconWidth(); }
	@Override public int getIconHeight() { return sprite == null ? 0 : sprite.getIconHeight(); }
	@Override public float getMinU() { return sprite == null ? 0 : sprite.getMinU(); }
	@Override public float getMaxU() { return sprite == null ? 0 : sprite.getMaxU(); }
	@Override public float getMinV() { return sprite == null ? 0 : sprite.getMinV(); }
	@Override public float getMaxV() { return sprite == null ? 0 : sprite.getMaxV(); }
	@Override public String getIconName() { return name; }
}
