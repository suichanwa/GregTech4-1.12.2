package gregtechmod.client;

import gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

/**
 * 1.7 registerIcon names are {@code domain:path} on the item or block sheet.
 * 1.12 stitches both sheets into the block atlas under {@code textures/items}
 * or {@code textures/blocks}.
 */
public final class GT_IconRegister implements IIconRegister {
	public int registered;
	public int filesPresent;
	private final TextureMap map;
	private final boolean items;

	public GT_IconRegister(TextureMap map, boolean items) {
		this.map = map;
		this.items = items;
	}

	@Override
	public IIcon registerIcon(String name) {
		String domain = "minecraft";
		String path = name == null ? "missing" : name;
		int colon = path.indexOf(':');
		if (colon >= 0) {
			domain = path.substring(0, colon);
			path = path.substring(colon + 1);
		}
		// 1.12 ResourceLocation lowercases domain and path. The asset files are stored that way.
		domain = domain.toLowerCase(java.util.Locale.ROOT);
		path = path.toLowerCase(java.util.Locale.ROOT);
		String folder = items ? "items/" : "blocks/";
		if (path.startsWith("items/") || path.startsWith("blocks/") || path.startsWith("textures/")) folder = "";
		ResourceLocation location = new ResourceLocation(domain, folder + path);
		boolean present = GT_IconRegister.class.getResource("/assets/" + domain + "/textures/" + folder + path + ".png") != null;
		registered++;
		if (present) filesPresent++;
		return new GT_SpriteIcon(name, location, map.registerSprite(location), present);
	}
}
