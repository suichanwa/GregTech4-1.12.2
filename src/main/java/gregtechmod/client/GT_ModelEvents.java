package gregtechmod.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.util.vector.Vector3f;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.interfaces.IIconContainer;
import gregtechmod.api.items.GT_MetaGenerated_Item;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.common.render.GT_IconState;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.renderer.color.IItemColor;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.client.model.ICustomModelLoader;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * One dynamic item model and one dynamic block model for every GregTech
 * registry name. Icons still come from the 1.7 registerIcons methods.
 */
@Mod.EventBusSubscriber(modid = GT_Mod.MODID, value = Side.CLIENT)
public final class GT_ModelEvents {
	public static final ModelResourceLocation ITEM_LOC = new ModelResourceLocation("gregtech_addon:dynitem", "inventory");
	public static final ModelResourceLocation BLOCK_LOC = new ModelResourceLocation("gregtech_addon:dynblock", "normal");
	static final Map<String, IBakedModel> ITEM_CACHE = new HashMap<String, IBakedModel>();
	static final Map<String, BakedQuad> QUAD_CACHE = new HashMap<String, BakedQuad>();
	private static final FaceBakeryHolder BAKERY = new FaceBakeryHolder();
	private static boolean proofRegistered;

	private GT_ModelEvents() {}

	@SubscribeEvent
	public static void registerModels(ModelRegistryEvent event) {
		if (!proofRegistered && "true".equalsIgnoreCase(System.getenv("GT4_PHASE6_PROOF"))) {
			proofRegistered = true;
			MinecraftForge.EVENT_BUS.register(new GT_Phase6Proof());
		}
		ModelLoaderRegistry.registerLoader(new Loader());
		int items = 0;
		int blocks = 0;
		for (Item item : Item.REGISTRY) {
			ResourceLocation name = item.getRegistryName();
			if (name == null || !"gregtech_addon".equals(name.getResourceDomain())) continue;
			ModelLoader.setCustomMeshDefinition(item, new ItemMeshDefinition() {
				@Override public ModelResourceLocation getModelLocation(ItemStack stack) { return ITEM_LOC; }
			});
			ModelBakery.registerItemVariants(item, ITEM_LOC);
			items++;
		}
		for (Block block : Block.REGISTRY) {
			ResourceLocation name = block.getRegistryName();
			if (name == null || !"gregtech_addon".equals(name.getResourceDomain())) continue;
			ModelLoader.setCustomStateMapper(block, new StateMapperBase() {
				@Override protected ModelResourceLocation getModelResourceLocation(IBlockState state) { return BLOCK_LOC; }
			});
			blocks++;
		}
		GT_Mod.logger.info("GT4 phase6 models registered items={} blocks={}", items, blocks);
	}

	@SubscribeEvent
	public static void registerItemColors(ColorHandlerEvent.Item event) {
		List<Item> tinted = new ArrayList<Item>();
		for (Item item : Item.REGISTRY) {
			if (item instanceof GT_MetaGenerated_Item) tinted.add(item);
		}
		if (tinted.isEmpty()) return;
		event.getItemColors().registerItemColorHandler(new IItemColor() {
			@Override
			public int colorMultiplier(ItemStack stack, int tintIndex) {
				if (tintIndex != 0 || !(stack.getItem() instanceof GT_MetaGenerated_Item)) return 0xFFFFFF;
				if (stack.getMetadata() < 0 || stack.getMetadata() >= 32000) return 0xFFFFFF;
				if (GT_Utility.getFluidForFilledItem(stack) != null) return 0xFFFFFF;
				short[] rgb = ((GT_MetaGenerated_Item) stack.getItem()).getRGBa(stack);
				if (rgb == null || rgb.length < 3) return 0xFFFFFF;
				return ((rgb[0] & 255) << 16) | ((rgb[1] & 255) << 8) | (rgb[2] & 255);
			}
		}, tinted.toArray(new Item[tinted.size()]));
	}

	@SubscribeEvent
	public static void stitch(TextureStitchEvent.Pre event) {
		if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) return;
		GT_IconRegister blocks = new GT_IconRegister(event.getMap(), false);
		GT_IconRegister items = new GT_IconRegister(event.getMap(), true);
		for (Block block : Block.REGISTRY) invokeRegister(block, "registerBlockIcons", blocks);
		for (Item item : Item.REGISTRY) invokeRegister(item, "registerIcons", items);
		GT_Mod.logger.info("GT4 phase6 sprites blocks={}/{} items={}/{}", blocks.filesPresent, blocks.registered, items.filesPresent, items.registered);
	}

	private static void invokeRegister(Object target, String methodName, GT_IconRegister register) {
		Class<?> cursor = target.getClass();
		while (cursor != null && cursor != Object.class) {
			try {
				Method method = cursor.getDeclaredMethod(methodName, net.minecraft.client.renderer.texture.IIconRegister.class);
				method.setAccessible(true);
				method.invoke(target, register);
				return;
			} catch (NoSuchMethodException ignored) {
				cursor = cursor.getSuperclass();
			} catch (Throwable e) {
				GT_Mod.logger.warn("GT4 phase6 icon register failed for {}", target.getClass().getName(), e);
				return;
			}
		}
	}

	static List<GT_SpriteIcon> itemLayers(ItemStack stack) {
		List<GT_SpriteIcon> layers = new ArrayList<GT_SpriteIcon>();
		IIcon icon = iconOf(stack);
		if (!(icon instanceof GT_SpriteIcon) || ((GT_SpriteIcon) icon).sprite == null) return layers;
		layers.add((GT_SpriteIcon) icon);
		if (!(stack.getItem() instanceof GT_MetaGenerated_Item)) return layers;
		int meta = stack.getMetadata();
		if (meta < 0 || meta >= 32000) return layers;
		GT_MetaGenerated_Item item = (GT_MetaGenerated_Item) stack.getItem();
		FluidStack fluid = GT_Utility.getFluidForFilledItem(stack);
		if (fluid != null && fluid.getFluid() != null) {
			ResourceLocation still = fluid.getFluid().getStill(fluid);
			if (still != null) {
				TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(still.toString());
				TextureAtlasSprite missing = Minecraft.getMinecraft().getTextureMapBlocks().getMissingSprite();
				if (sprite != null && sprite != missing) layers.add(new GT_SpriteIcon(still.toString(), still, sprite, true));
			}
		}
		IIconContainer container = item.getIconContainer(meta);
		if (container != null && container.getOverlayIcon() instanceof GT_SpriteIcon) {
			GT_SpriteIcon overlay = (GT_SpriteIcon) container.getOverlayIcon();
			if (overlay.sprite != null) layers.add(overlay);
		}
		return layers;
	}

	public static IIcon iconOf(ItemStack stack) {
		if (stack == null || stack.isEmpty()) return null;
		Item item = stack.getItem();
		int meta = stack.getItemDamage();
		IIcon icon = invokeIcon(item, "getIconFromDamage", new Class<?>[] { int.class }, new Object[] { meta });
		if (icon == null) icon = fieldIcon(item);
		if (icon == null && item instanceof ItemBlock) {
			Block block = ((ItemBlock) item).getBlock();
			icon = GT_IconState.sideMetaIcon(block, 4, meta);
			if (icon == null) icon = GT_IconState.sideMetaIcon(block, 1, meta);
		}
		return icon;
	}

	private static IIcon invokeIcon(Object target, String name, Class<?>[] params, Object[] args) {
		Class<?> cursor = target.getClass();
		while (cursor != null && cursor != Object.class) {
			try {
				Method method = cursor.getDeclaredMethod(name, params);
				method.setAccessible(true);
				Object value = method.invoke(target, args);
				return value instanceof IIcon ? (IIcon) value : null;
			} catch (NoSuchMethodException ignored) {
				cursor = cursor.getSuperclass();
			} catch (Throwable ignored) {
				return null;
			}
		}
		return null;
	}

	private static IIcon fieldIcon(Object target) {
		Class<?> cursor = target.getClass();
		while (cursor != null && cursor != Object.class) {
			try {
				Field field = cursor.getDeclaredField("mIcon");
				field.setAccessible(true);
				Object value = field.get(target);
				return value instanceof IIcon ? (IIcon) value : null;
			} catch (NoSuchFieldException ignored) {
				cursor = cursor.getSuperclass();
			} catch (Throwable ignored) {
				return null;
			}
		}
		return null;
	}

	static BakedQuad quad(EnumFacing face, IIcon icon) {
		if (!(icon instanceof GT_SpriteIcon) || ((GT_SpriteIcon) icon).sprite == null) return null;
		GT_SpriteIcon spriteIcon = (GT_SpriteIcon) icon;
		String key = face.getIndex() + ":" + spriteIcon.location;
		BakedQuad cached = QUAD_CACHE.get(key);
		if (cached != null) return cached;
		BlockFaceUV uv = new BlockFaceUV(new float[] { 0, 0, 16, 16 }, 0);
		BlockPartFace part = new BlockPartFace(null, -1, "", uv);
		BakedQuad baked = BAKERY.baker.makeBakedQuad(new Vector3f(0, 0, 0), new Vector3f(16, 16, 16), part, spriteIcon.sprite, face, ModelRotation.X0_Y0, null, false, true);
		QUAD_CACHE.put(key, baked);
		return baked;
	}

	private static final class FaceBakeryHolder {
		final net.minecraft.client.renderer.block.model.FaceBakery baker = new net.minecraft.client.renderer.block.model.FaceBakery();
	}

	public static final class Loader implements ICustomModelLoader {
		@Override public void onResourceManagerReload(net.minecraft.client.resources.IResourceManager manager) { ITEM_CACHE.clear(); QUAD_CACHE.clear(); }
		@Override public boolean accepts(ResourceLocation location) {
			return "gregtech_addon".equals(location.getResourceDomain()) && ("dynitem".equals(location.getResourcePath()) || "dynblock".equals(location.getResourcePath()));
		}
		@Override public IModel loadModel(ResourceLocation location) {
			final boolean item = "dynitem".equals(location.getResourcePath());
			return new IModel() {
				@Override public IBakedModel bake(net.minecraftforge.common.model.IModelState state, net.minecraft.client.renderer.vertex.VertexFormat format, java.util.function.Function<ResourceLocation, TextureAtlasSprite> getter) {
					return item ? new ItemModel() : new BlockModel();
				}
			};
		}
	}

	public static final class ItemModel implements IBakedModel {
		private final ItemOverrideList overrides = new ItemOverrideList(Collections.<net.minecraft.client.renderer.block.model.ItemOverride>emptyList()) {
			@Override
			public IBakedModel handleItemState(IBakedModel original, ItemStack stack, World world, EntityLivingBase entity) {
				List<GT_SpriteIcon> layers = itemLayers(stack);
				if (layers.isEmpty()) return missing();
				StringBuilder keyBuilder = new StringBuilder();
				com.google.common.collect.ImmutableList.Builder<ResourceLocation> locations = com.google.common.collect.ImmutableList.builder();
				final Map<ResourceLocation, TextureAtlasSprite> sprites = new HashMap<ResourceLocation, TextureAtlasSprite>();
				for (GT_SpriteIcon layer : layers) {
					keyBuilder.append(layer.location.toString()).append('|');
					locations.add(layer.location);
					sprites.put(layer.location, layer.sprite);
				}
				String key = keyBuilder.toString();
				IBakedModel cached = ITEM_CACHE.get(key);
				if (cached != null) return cached;
				IBakedModel baked = new ItemLayerModel(locations.build()).bake(TRSRTransformation.identity(), DefaultVertexFormats.ITEM, new java.util.function.Function<ResourceLocation, TextureAtlasSprite>() {
					@Override public TextureAtlasSprite apply(ResourceLocation location) {
						TextureAtlasSprite sprite = sprites.get(location);
						return sprite != null ? sprite : Minecraft.getMinecraft().getTextureMapBlocks().getMissingSprite();
					}
				});
				ITEM_CACHE.put(key, baked);
				return baked;
			}
		};

		@Override public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) { return Collections.emptyList(); }
		@Override public boolean isAmbientOcclusion() { return false; }
		@Override public boolean isGui3d() { return false; }
		@Override public boolean isBuiltInRenderer() { return false; }
		@Override public TextureAtlasSprite getParticleTexture() { return Minecraft.getMinecraft().getTextureMapBlocks().getMissingSprite(); }
		@Override public ItemCameraTransforms getItemCameraTransforms() { return ItemCameraTransforms.DEFAULT; }
		@Override public ItemOverrideList getOverrides() { return overrides; }
	}

	public static final class BlockModel implements IBakedModel {
		@Override
		public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
			if (side == null || state == null) return Collections.emptyList();
			IIcon icon = null;
			if (state instanceof IExtendedBlockState) {
				IIcon[] icons = ((IExtendedBlockState) state).getValue(GT_IconState.ICONS);
				if (icons != null && side.getIndex() < icons.length) icon = icons[side.getIndex()];
			}
			if (icon == null) {
				int meta = 0;
				try { meta = state.getBlock().getMetaFromState(state); } catch (RuntimeException ignored) {}
				icon = GT_IconState.sideMetaIcon(state.getBlock(), side.getIndex(), meta);
			}
			if (icon == null) icon = GregTech_API.FAIL_ICON;
			BakedQuad baked = quad(side, icon);
			if (baked == null) return Collections.emptyList();
			return Collections.singletonList(baked);
		}

		@Override public boolean isAmbientOcclusion() { return true; }
		@Override public boolean isGui3d() { return true; }
		@Override public boolean isBuiltInRenderer() { return false; }
		@Override public TextureAtlasSprite getParticleTexture() { return Minecraft.getMinecraft().getTextureMapBlocks().getMissingSprite(); }
		@Override public ItemCameraTransforms getItemCameraTransforms() { return ItemCameraTransforms.DEFAULT; }
		@Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
	}

	static IBakedModel missing() {
		return Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getModelManager().getMissingModel();
	}
}
