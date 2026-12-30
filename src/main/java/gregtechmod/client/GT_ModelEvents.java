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
import gregtechmod.api.interfaces.IMetaTileEntity;
import gregtechmod.api.items.GT_MetaGenerated_Item;
import gregtechmod.api.metatileentity.MetaPipeEntity;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.common.blocks.GT_BlockMetaID_Machine;
import gregtechmod.common.render.GT_IconState;
import gregtechmod.common.render.GT_IconState.PipeInfo;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
import net.minecraft.client.renderer.block.model.ModelBakery;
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
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ICustomModelLoader;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.client.model.PerspectiveMapWrapper;
import net.minecraftforge.client.model.pipeline.UnpackedBakedQuad;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Dynamic 3D block/pipe models and 2D item models for every GregTech registry name.
 * Icons still come from the 1.7 registerIcons methods.
 */
@Mod.EventBusSubscriber(modid = GT_Mod.MODID, value = Side.CLIENT)
public final class GT_ModelEvents {
	public static final ModelResourceLocation ITEM_LOC = new ModelResourceLocation("gregtech_addon:dynitem", "inventory");
	public static final ModelResourceLocation BLOCK_LOC = new ModelResourceLocation("gregtech_addon:dynblock", "normal");
	static final Map<String, IBakedModel> ITEM_CACHE = new HashMap<String, IBakedModel>();
	static final Map<String, BakedQuad> QUAD_CACHE = new HashMap<String, BakedQuad>();
	private static final FaceBakeryHolder BAKERY = new FaceBakeryHolder();
	private static boolean proofRegistered;

	// Standard vanilla 1.12.2 block/block.json camera transforms.
	@SuppressWarnings("deprecation")
	static final ItemCameraTransforms BLOCK_TRANSFORMS = new ItemCameraTransforms(
		new ItemTransformVec3f(new Vector3f(75F, 225F, 0F), new Vector3f(0F, 0.15625F, 0F), new Vector3f(0.375F, 0.375F, 0.375F)), // thirdperson_left
		new ItemTransformVec3f(new Vector3f(75F, 45F, 0F), new Vector3f(0F, 0.15625F, 0F), new Vector3f(0.375F, 0.375F, 0.375F)),  // thirdperson_right
		new ItemTransformVec3f(new Vector3f(0F, 225F, 0F), new Vector3f(0F, 0F, 0F), new Vector3f(0.4F, 0.4F, 0.4F)),             // firstperson_left
		new ItemTransformVec3f(new Vector3f(0F, 45F, 0F), new Vector3f(0F, 0F, 0F), new Vector3f(0.4F, 0.4F, 0.4F)),              // firstperson_right
		ItemTransformVec3f.DEFAULT,                                                                                                  // head
		new ItemTransformVec3f(new Vector3f(30F, 225F, 0F), new Vector3f(0F, 0F, 0F), new Vector3f(0.625F, 0.625F, 0.625F)),      // gui
		new ItemTransformVec3f(new Vector3f(0F, 0F, 0F), new Vector3f(0F, 0.1875F, 0F), new Vector3f(0.25F, 0.25F, 0.25F)),       // ground
		new ItemTransformVec3f(new Vector3f(0F, 0F, 0F), new Vector3f(0F, 0F, 0F), new Vector3f(0.5F, 0.5F, 0.5F))                // fixed
	);

	// Standard vanilla 1.12.2 item/generated.json camera transforms.
	@SuppressWarnings("deprecation")
	static final ItemCameraTransforms GENERATED_TRANSFORMS = new ItemCameraTransforms(
		new ItemTransformVec3f(new Vector3f(0F, 0F, 0F), new Vector3f(0F, 0.1875F, 0.0625F), new Vector3f(0.55F, 0.55F, 0.55F)),            // thirdperson_left
		new ItemTransformVec3f(new Vector3f(0F, 0F, 0F), new Vector3f(0F, 0.1875F, 0.0625F), new Vector3f(0.55F, 0.55F, 0.55F)),            // thirdperson_right
		new ItemTransformVec3f(new Vector3f(0F, 90F, -25F), new Vector3f(0.070625F, 0.2F, 0.070625F), new Vector3f(0.68F, 0.68F, 0.68F)),   // firstperson_left
		new ItemTransformVec3f(new Vector3f(0F, -90F, 25F), new Vector3f(0.070625F, 0.2F, 0.070625F), new Vector3f(0.68F, 0.68F, 0.68F)),   // firstperson_right
		new ItemTransformVec3f(new Vector3f(0F, 180F, 0F), new Vector3f(0F, 0.8125F, 0.4375F), new Vector3f(1F, 1F, 1F)),                 // head
		ItemTransformVec3f.DEFAULT,                                                                                                           // gui
		new ItemTransformVec3f(new Vector3f(0F, 0F, 0F), new Vector3f(0F, 0.125F, 0F), new Vector3f(0.5F, 0.5F, 0.5F)),                     // ground
		new ItemTransformVec3f(new Vector3f(0F, 180F, 0F), new Vector3f(0F, 0F, 0F), new Vector3f(1F, 1F, 1F))                            // fixed
	);

	// Standard vanilla 1.12.2 item/handheld.json camera transforms.
	@SuppressWarnings("deprecation")
	static final ItemCameraTransforms HANDHELD_TRANSFORMS = new ItemCameraTransforms(
		new ItemTransformVec3f(new Vector3f(0F, 90F, -55F), new Vector3f(0F, 0.25F, 0.03125F), new Vector3f(0.85F, 0.85F, 0.85F)),          // thirdperson_left
		new ItemTransformVec3f(new Vector3f(0F, -90F, 55F), new Vector3f(0F, 0.25F, 0.03125F), new Vector3f(0.85F, 0.85F, 0.85F)),          // thirdperson_right
		new ItemTransformVec3f(new Vector3f(0F, 90F, -25F), new Vector3f(0.070625F, 0.2F, 0.070625F), new Vector3f(0.68F, 0.68F, 0.68F)),   // firstperson_left
		new ItemTransformVec3f(new Vector3f(0F, -90F, 25F), new Vector3f(0.070625F, 0.2F, 0.070625F), new Vector3f(0.68F, 0.68F, 0.68F)),   // firstperson_right
		new ItemTransformVec3f(new Vector3f(0F, 180F, 0F), new Vector3f(0F, 0.8125F, 0.4375F), new Vector3f(1F, 1F, 1F)),                 // head
		ItemTransformVec3f.DEFAULT,                                                                                                           // gui
		new ItemTransformVec3f(new Vector3f(0F, 0F, 0F), new Vector3f(0F, 0.125F, 0F), new Vector3f(0.5F, 0.5F, 0.5F)),                     // ground
		new ItemTransformVec3f(new Vector3f(0F, 180F, 0F), new Vector3f(0F, 0F, 0F), new Vector3f(1F, 1F, 1F))                            // fixed
	);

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
				if (!(stack.getItem() instanceof GT_MetaGenerated_Item)) return 0xFFFFFF;
				if (stack.getMetadata() < 0 || stack.getMetadata() >= 32000) return 0xFFFFFF;
				FluidStack fluid = GT_Utility.getFluidForFilledItem(stack);
				if (fluid != null && fluid.getFluid() != null) {
					if (tintIndex == 1) {
						int color = fluid.getFluid().getColor(fluid) & 0xFFFFFF;
						return color != 0 ? color : 0xFFFFFF;
					}
					return 0xFFFFFF;
				}
				if (tintIndex != 0) return 0xFFFFFF;
				short[] rgb = ((GT_MetaGenerated_Item) stack.getItem()).getRGBa(stack);
				if (rgb == null || rgb.length < 3) return 0xFFFFFF;
				return ((rgb[0] & 255) << 16) | ((rgb[1] & 255) << 8) | (rgb[2] & 255);
			}
		}, tinted.toArray(new Item[tinted.size()]));
	}

	// Registered before GT_LiquidAndFuelLoader runs in init, so stitch GT4 fluid sprites explicitly.
	private static final String[] GT4_FLUID_SPRITES = new String[] {
		"berylium", "calcium", "calciumcarbonate", "chlorine", "deuterium", "glyceryl",
		"helium", "helium-3", "heliumplasma", "hydrogen", "lithium", "mercury",
		"methane", "nitrocoalfuel", "nitrofuel", "nitrogen", "nitrogendioxide", "potassium",
		"silicon", "sodium", "sodiumpersulfate", "steam", "tritium", "wolframium"
	};

	@SubscribeEvent
	public static void stitch(TextureStitchEvent.Pre event) {
		if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) return;
		GT_IconRegister blocks = new GT_IconRegister(event.getMap(), false);
		GT_IconRegister items = new GT_IconRegister(event.getMap(), true);
		for (Block block : Block.REGISTRY) {
			if (block.getClass().getName().startsWith("gregtechmod.")) invokeRegister(block, "registerBlockIcons", blocks);
		}
		for (Item item : Item.REGISTRY) {
			if (item.getClass().getName().startsWith("gregtechmod.")) invokeRegister(item, "registerIcons", items);
		}
		java.util.Set<ResourceLocation> fluidLocs = new java.util.LinkedHashSet<ResourceLocation>();
		for (String name : GT4_FLUID_SPRITES) {
			fluidLocs.add(new ResourceLocation("gregtech_addon", "blocks/fluids/fluid." + name));
		}
		for (net.minecraftforge.fluids.Fluid fluid : gregtechmod.common.GT_FluidRegistry.sFluids) {
			if (fluid == null) continue;
			if (fluid.getStill() != null) fluidLocs.add(fluid.getStill());
			if (fluid.getFlowing() != null) fluidLocs.add(fluid.getFlowing());
		}
		for (ResourceLocation loc : fluidLocs) {
			event.getMap().registerSprite(loc);
		}
		GT_Mod.logger.info("GT4 phase6 sprites blocks={}/{} items={}/{} fluids={}", blocks.filesPresent, blocks.registered, items.filesPresent, items.registered, fluidLocs.size());
	}

	private static void invokeRegister(Object target, String methodName, GT_IconRegister register) {
		Class<?> cursor = target.getClass();
		while (cursor != null && cursor != Object.class) {
			try {
				Method method = cursor.getDeclaredMethod(methodName, gregtechmod.compat.net.minecraft.client.renderer.texture.IIconRegister.class);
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
		IIconContainer container = item.getIconContainer(meta);
		if (container != null && container.getOverlayIcon() instanceof GT_SpriteIcon) {
			GT_SpriteIcon overlay = (GT_SpriteIcon) container.getOverlayIcon();
			if (overlay.sprite != null) layers.add(overlay);
		}
		return layers;
	}

	private static void putItemVertex(UnpackedBakedQuad.Builder builder, float x, float y, float z, float u, float v, float nx, float ny, float nz) {
		for (int e = 0; e < DefaultVertexFormats.ITEM.getElementCount(); e++) {
			VertexFormatElement elem = DefaultVertexFormats.ITEM.getElement(e);
			switch (elem.getUsage()) {
				case POSITION: builder.put(e, x, y, z, 1F); break;
				case COLOR: builder.put(e, 1F, 1F, 1F, 1F); break;
				case UV:
					if (elem.getIndex() == 0) builder.put(e, u, v, 0F, 1F);
					else builder.put(e);
					break;
				case NORMAL: builder.put(e, nx, ny, nz, 0F); break;
				default: builder.put(e); break;
			}
		}
	}

	private static BakedQuad makeCellFluidQuad(TextureAtlasSprite sprite, EnumFacing face) {
		UnpackedBakedQuad.Builder builder = new UnpackedBakedQuad.Builder(DefaultVertexFormats.ITEM);
		builder.setQuadTint(1);
		builder.setQuadOrientation(face);
		builder.setTexture(sprite);
		builder.setApplyDiffuseLighting(false);
		float x0 = 7F / 16F, x1 = 9F / 16F;
		float y0 = 3F / 16F, y1 = 13F / 16F;
		float z0 = 7.6F / 16F, z1 = 8.4F / 16F;
		float u0 = sprite.getInterpolatedU(7D), u1 = sprite.getInterpolatedU(9D);
		float v0 = sprite.getInterpolatedV(3D), v1 = sprite.getInterpolatedV(13D);
		if (face == EnumFacing.SOUTH) {
			putItemVertex(builder, x0, y1, z1, u0, v0, 0F, 0F, 1F);
			putItemVertex(builder, x0, y0, z1, u0, v1, 0F, 0F, 1F);
			putItemVertex(builder, x1, y0, z1, u1, v1, 0F, 0F, 1F);
			putItemVertex(builder, x1, y1, z1, u1, v0, 0F, 0F, 1F);
		} else {
			putItemVertex(builder, x1, y1, z0, u0, v0, 0F, 0F, -1F);
			putItemVertex(builder, x1, y0, z0, u0, v1, 0F, 0F, -1F);
			putItemVertex(builder, x0, y0, z0, u1, v1, 0F, 0F, -1F);
			putItemVertex(builder, x0, y1, z0, u1, v0, 0F, 0F, -1F);
		}
		return builder.build();
	}

	private static IBakedModel bakeFilledCellModel(final GT_SpriteIcon overlay, ResourceLocation stillLoc, TextureAtlasSprite fluidSprite, boolean handheld) {
		String key = "cell:" + overlay.location + "|" + stillLoc + "|" + (handheld ? "h" : "g");
		IBakedModel cached = ITEM_CACHE.get(key);
		if (cached != null) return cached;
		IBakedModel shell = new ItemLayerModel(com.google.common.collect.ImmutableList.of(overlay.location))
			.bake(TRSRTransformation.identity(), DefaultVertexFormats.ITEM, new java.util.function.Function<ResourceLocation, TextureAtlasSprite>() {
				@Override public TextureAtlasSprite apply(ResourceLocation location) {
					return overlay.sprite != null ? overlay.sprite : Minecraft.getMinecraft().getTextureMapBlocks().getMissingSprite();
				}
			});
		List<BakedQuad> quads = new ArrayList<BakedQuad>(shell.getQuads(null, null, 0L));
		for (EnumFacing face : EnumFacing.VALUES) {
			quads.addAll(shell.getQuads(null, face, 0L));
		}
		quads.add(makeCellFluidQuad(fluidSprite, EnumFacing.NORTH));
		quads.add(makeCellFluidQuad(fluidSprite, EnumFacing.SOUTH));
		IBakedModel model = new BakedFlatItemModel(Collections.unmodifiableList(quads), overlay.sprite);
		IBakedModel wrapped = new TransformedItemModel(model, handheld ? HANDHELD_TRANSFORMS : GENERATED_TRANSFORMS);
		ITEM_CACHE.put(key, wrapped);
		return wrapped;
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

	private static IIcon resolveMteIcon(IMetaTileEntity mte, int side, byte facing, boolean active, boolean redstone) {
		IIcon icon = mte.getTextureIcon((byte) side, facing, active, redstone);
		if (icon == null) {
			int idx = mte.getTextureIndex((byte) side, facing, active, redstone);
			if (idx >= 0 && idx < GT_BlockMetaID_Machine.mIcons.length) icon = GT_BlockMetaID_Machine.mIcons[idx];
		}
		return icon == null ? GregTech_API.FAIL_ICON : icon;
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

	static TextureAtlasSprite spriteOf(IIcon icon) {
		if (icon instanceof GT_SpriteIcon && ((GT_SpriteIcon) icon).sprite != null) {
			return ((GT_SpriteIcon) icon).sprite;
		}
		if (GregTech_API.FAIL_ICON instanceof GT_SpriteIcon && ((GT_SpriteIcon) GregTech_API.FAIL_ICON).sprite != null) {
			return ((GT_SpriteIcon) GregTech_API.FAIL_ICON).sprite;
		}
		return Minecraft.getMinecraft().getTextureMapBlocks().getMissingSprite();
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

	static BakedQuad boxQuad(Vector3f from, Vector3f to, EnumFacing face, IIcon icon) {
		TextureAtlasSprite sprite = spriteOf(icon);
		if (sprite == null) return null;
		BlockFaceUV uv = new BlockFaceUV(new float[] { 0, 0, 16, 16 }, 0);
		BlockPartFace part = new BlockPartFace(null, -1, "", uv);
		return BAKERY.baker.makeBakedQuad(from, to, part, sprite, face, ModelRotation.X0_Y0, null, false, true);
	}

	static BakedQuad reverseQuad(BakedQuad src) {
		int[] d = src.getVertexData().clone();
		int stride = d.length / 4;
		// Swap vertex 1 and vertex 3 to flip winding order for inward-facing frame quads.
		for (int i = 0; i < stride; i++) {
			int tmp = d[stride + i];
			d[stride + i] = d[stride * 3 + i];
			d[stride * 3 + i] = tmp;
		}
		return new BakedQuad(d, src.getTintIndex(), src.getFace().getOpposite(), src.getSprite(), src.shouldApplyDiffuseLighting(), src.getFormat());
	}

	static void addBoxFace(List<BakedQuad> out, float x0, float y0, float z0, float x1, float y1, float z1, EnumFacing face, IIcon icon, boolean alsoInside) {
		BakedQuad q = boxQuad(new Vector3f(x0, y0, z0), new Vector3f(x1, y1, z1), face, icon);
		if (q == null) return;
		out.add(q);
		if (alsoInside) out.add(reverseQuad(q));
	}

	static void addBox(List<BakedQuad> out, float x0, float y0, float z0, float x1, float y1, float z1, IIcon sideIcon, IIcon[] faceIcons, int skipMask, boolean alsoInside) {
		for (EnumFacing face : EnumFacing.VALUES) {
			int idx = face.getIndex();
			if ((skipMask & (1 << idx)) != 0) continue;
			IIcon icon = (faceIcons != null && faceIcons[idx] != null) ? faceIcons[idx] : sideIcon;
			addBoxFace(out, x0, y0, z0, x1, y1, z1, face, icon, alsoInside);
		}
	}

	static void buildPipeQuads(List<BakedQuad> out, float thickness, byte connections, boolean renderInside, IIcon sideIcon, IIcon[] faceIcons, int[] covers) {
		if ((connections & 192) != 0) {
			// Concrete foam or concrete encased pipe: full 1x1x1 cube.
			addBox(out, 0, 0, 0, 16, 16, 16, sideIcon, faceIcons, 0, false);
			return;
		}
		if (thickness >= 1.0F) {
			// Frames: full cube with inward faces when renderInside is true.
			addBox(out, 0, 0, 0, 16, 16, 16, sideIcon, faceIcons, 0, renderInside);
			return;
		}
		float sp = (1.0F - thickness) * 0.5F;
		float lo = sp * 16.0F;
		float hi = 16.0F - lo;
		int conn = connections & 63;

		// Center hub: skip faces that extend into a connected arm.
		addBox(out, lo, lo, lo, hi, hi, hi, sideIcon, faceIcons, conn, false);

		// Connected arms: sleeve faces use sideIcon, end cap uses faceIcons[d].
		if ((conn & (1 << 0)) != 0) { // DOWN (-Y)
			addBox(out, lo, 0, lo, hi, lo, hi, sideIcon, null, 1 << 1 | 1 << 0, false);
			addBoxFace(out, lo, 0, lo, hi, lo, hi, EnumFacing.DOWN, faceIcons[0] != null ? faceIcons[0] : sideIcon, false);
		}
		if ((conn & (1 << 1)) != 0) { // UP (+Y)
			addBox(out, lo, hi, lo, hi, 16, hi, sideIcon, null, 1 << 0 | 1 << 1, false);
			addBoxFace(out, lo, hi, lo, hi, 16, hi, EnumFacing.UP, faceIcons[1] != null ? faceIcons[1] : sideIcon, false);
		}
		if ((conn & (1 << 2)) != 0) { // NORTH (-Z)
			addBox(out, lo, lo, 0, hi, hi, lo, sideIcon, null, 1 << 3 | 1 << 2, false);
			addBoxFace(out, lo, lo, 0, hi, hi, lo, EnumFacing.NORTH, faceIcons[2] != null ? faceIcons[2] : sideIcon, false);
		}
		if ((conn & (1 << 3)) != 0) { // SOUTH (+Z)
			addBox(out, lo, lo, hi, hi, hi, 16, sideIcon, null, 1 << 2 | 1 << 3, false);
			addBoxFace(out, lo, lo, hi, hi, hi, 16, EnumFacing.SOUTH, faceIcons[3] != null ? faceIcons[3] : sideIcon, false);
		}
		if ((conn & (1 << 4)) != 0) { // WEST (-X)
			addBox(out, 0, lo, lo, lo, hi, hi, sideIcon, null, 1 << 5 | 1 << 4, false);
			addBoxFace(out, 0, lo, lo, lo, hi, hi, EnumFacing.WEST, faceIcons[4] != null ? faceIcons[4] : sideIcon, false);
		}
		if ((conn & (1 << 5)) != 0) { // EAST (+X)
			addBox(out, hi, lo, lo, 16, hi, hi, sideIcon, null, 1 << 4 | 1 << 5, false);
			addBoxFace(out, hi, lo, lo, 16, hi, hi, EnumFacing.EAST, faceIcons[5] != null ? faceIcons[5] : sideIcon, false);
		}

		// Covers flush at block faces.
		if (covers != null) {
			if (covers[0] != 0) addBox(out, 0, 0, 0, 16, 1, 16, faceIcons[0], null, 0, false);
			if (covers[1] != 0) addBox(out, 0, 15, 0, 16, 16, 16, faceIcons[1], null, 0, false);
			if (covers[2] != 0) addBox(out, 0, 0, 0, 16, 16, 1, faceIcons[2], null, 0, false);
			if (covers[3] != 0) addBox(out, 0, 0, 15, 16, 16, 16, faceIcons[3], null, 0, false);
			if (covers[4] != 0) addBox(out, 0, 0, 0, 1, 16, 16, faceIcons[4], null, 0, false);
			if (covers[5] != 0) addBox(out, 15, 0, 0, 16, 16, 16, faceIcons[5], null, 0, false);
		}
	}

	private static IBakedModel bakeBlockItemModel(ItemStack stack) {
		ItemBlock itemBlock = (ItemBlock) stack.getItem();
		Block block = itemBlock.getBlock();
		int meta = stack.getItemDamage();
		String key = "block3d:" + block.getRegistryName() + ":" + meta;
		IBakedModel cached = ITEM_CACHE.get(key);
		if (cached != null) return cached;

		List<BakedQuad> quads = new ArrayList<BakedQuad>();
		IIcon[] icons = new IIcon[6];
		if (block instanceof GT_BlockMetaID_Machine && meta >= 16 && meta < GregTech_API.mMetaTileList.length && GregTech_API.mMetaTileList[meta] != null) {
			IMetaTileEntity mte = GregTech_API.mMetaTileList[meta];
			if (mte instanceof MetaPipeEntity) {
				MetaPipeEntity pipe = (MetaPipeEntity) mte;
				float thickness = pipe.getThickNess();
				if (thickness < 1.0F) {
					// Render pipe vertically so top bore and metal body are both clear in GUI/hand.
					IIcon side = resolveMteIcon(pipe, 2, (byte) 3, false, false);
					IIcon end = resolveMteIcon(pipe, 1, (byte) 3, true, false);
					icons[0] = end;
					icons[1] = end;
					icons[2] = side;
					icons[3] = side;
					icons[4] = side;
					icons[5] = side;
					buildPipeQuads(quads, thickness, (byte) 3, false, side, icons, null);
				} else {
					for (int side = 0; side < 6; side++) icons[side] = resolveMteIcon(pipe, side, (byte) 0, false, false);
					addBox(quads, 0, 0, 0, 16, 16, 16, icons[2], icons, 0, pipe.renderInside());
				}
			} else {
				// Use facing=2 (NORTH) so machine fronts face forward in MC's standard [30,225,0] GUI transform.
				for (int side = 0; side < 6; side++) icons[side] = resolveMteIcon(mte, side, (byte) 2, false, false);
				addBox(quads, 0, 0, 0, 16, 16, 16, icons[2], icons, 0, false);
			}
		} else {
			for (int side = 0; side < 6; side++) {
				IIcon icon = GT_IconState.sideMetaIcon(block, side, meta);
				icons[side] = icon != null ? icon : GregTech_API.FAIL_ICON;
			}
			addBox(quads, 0, 0, 0, 16, 16, 16, icons[2], icons, 0, false);
		}
		TextureAtlasSprite particle = spriteOf(icons[0] != null ? icons[0] : GregTech_API.FAIL_ICON);
		IBakedModel model = new BakedBlockItemModel(Collections.unmodifiableList(quads), particle);
		ITEM_CACHE.put(key, model);
		return model;
	}

	private static final class TransformedItemModel implements IBakedModel {
		private final IBakedModel delegate;
		private final ItemCameraTransforms transforms;
		private final com.google.common.collect.ImmutableMap<ItemCameraTransforms.TransformType, TRSRTransformation> transformMap;

		TransformedItemModel(IBakedModel delegate, ItemCameraTransforms transforms) {
			this.delegate = delegate;
			this.transforms = transforms;
			this.transformMap = PerspectiveMapWrapper.getTransforms(transforms);
		}

		@Override public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) { return delegate.getQuads(state, side, rand); }
		@Override public boolean isAmbientOcclusion() { return delegate.isAmbientOcclusion(); }
		@Override public boolean isGui3d() { return delegate.isGui3d(); }
		@Override public boolean isBuiltInRenderer() { return delegate.isBuiltInRenderer(); }
		@Override public TextureAtlasSprite getParticleTexture() { return delegate.getParticleTexture(); }
		@Override public ItemCameraTransforms getItemCameraTransforms() { return transforms; }
		@Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }

		@Override
		public org.apache.commons.lang3.tuple.Pair<? extends IBakedModel, javax.vecmath.Matrix4f> handlePerspective(ItemCameraTransforms.TransformType cameraTransformType) {
			return PerspectiveMapWrapper.handlePerspective(this, transformMap, cameraTransformType);
		}
	}

	private static final class BakedFlatItemModel implements IBakedModel {
		private final List<BakedQuad> quads;
		private final TextureAtlasSprite particle;

		BakedFlatItemModel(List<BakedQuad> quads, TextureAtlasSprite particle) {
			this.quads = quads;
			this.particle = particle;
		}

		@Override public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) { return side == null ? quads : Collections.<BakedQuad>emptyList(); }
		@Override public boolean isAmbientOcclusion() { return false; }
		@Override public boolean isGui3d() { return false; }
		@Override public boolean isBuiltInRenderer() { return false; }
		@Override public TextureAtlasSprite getParticleTexture() { return particle; }
		@Override public ItemCameraTransforms getItemCameraTransforms() { return GENERATED_TRANSFORMS; }
		@Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
	}

	private static final class BakedBlockItemModel implements IBakedModel {
		private final List<BakedQuad> quads;
		private final TextureAtlasSprite particle;

		BakedBlockItemModel(List<BakedQuad> quads, TextureAtlasSprite particle) {
			this.quads = quads;
			this.particle = particle;
		}

		@Override public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) { return side == null ? quads : Collections.<BakedQuad>emptyList(); }
		@Override public boolean isAmbientOcclusion() { return true; }
		@Override public boolean isGui3d() { return true; }
		@Override public boolean isBuiltInRenderer() { return false; }
		@Override public TextureAtlasSprite getParticleTexture() { return particle; }
		@Override public ItemCameraTransforms getItemCameraTransforms() { return BLOCK_TRANSFORMS; }
		@Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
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
				if (stack.getItem() instanceof ItemBlock) {
					return bakeBlockItemModel(stack);
				}
				boolean handheld = stack.getItem().isFull3D();
				if (stack.getItem() instanceof GT_MetaGenerated_Item && stack.getMetadata() >= 0 && stack.getMetadata() < 32000) {
					FluidStack fluid = GT_Utility.getFluidForFilledItem(stack);
					if (fluid != null && fluid.getFluid() != null) {
						ResourceLocation still = fluid.getFluid().getStill(fluid);
						IIconContainer container = ((GT_MetaGenerated_Item) stack.getItem()).getIconContainer(stack.getMetadata());
						if (still != null && container != null && container.getOverlayIcon() instanceof GT_SpriteIcon) {
							GT_SpriteIcon overlay = (GT_SpriteIcon) container.getOverlayIcon();
							TextureAtlasSprite fluidSprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(still.toString());
							TextureAtlasSprite missing = Minecraft.getMinecraft().getTextureMapBlocks().getMissingSprite();
							if (overlay.sprite != null && fluidSprite != null && fluidSprite != missing) {
								return bakeFilledCellModel(overlay, still, fluidSprite, handheld);
							}
						}
					}
				}
				List<GT_SpriteIcon> layers = itemLayers(stack);
				if (layers.isEmpty()) return missing();
				StringBuilder keyBuilder = new StringBuilder(handheld ? "h:" : "g:");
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
				IBakedModel wrapped = new TransformedItemModel(baked, handheld ? HANDHELD_TRANSFORMS : GENERATED_TRANSFORMS);
				ITEM_CACHE.put(key, wrapped);
				return wrapped;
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
			if (state == null) return Collections.emptyList();
			PipeInfo pipe = null;
			if (state instanceof IExtendedBlockState) {
				IExtendedBlockState ext = (IExtendedBlockState) state;
				if (ext.getUnlistedNames().contains(GT_IconState.PIPE_INFO)) {
					pipe = ext.getValue(GT_IconState.PIPE_INFO);
				}
			}
			if (pipe != null && (pipe.connections & 192) == 0) {
				if (side != null) return Collections.emptyList();
				List<BakedQuad> quads = new ArrayList<BakedQuad>(24);
				buildPipeQuads(quads, pipe.thickness, pipe.connections, pipe.renderInside, pipe.sideIcon, pipe.icons, pipe.covers);
				return quads;
			}
			if (side == null) return Collections.emptyList();
			IIcon icon = null;
			if (state instanceof IExtendedBlockState) {
				IExtendedBlockState ext = (IExtendedBlockState) state;
				if (ext.getUnlistedNames().contains(GT_IconState.ICONS)) {
					IIcon[] icons = ext.getValue(GT_IconState.ICONS);
					if (icons != null && side.getIndex() < icons.length) icon = icons[side.getIndex()];
				}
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
		@Override public TextureAtlasSprite getParticleTexture() { return spriteOf(GregTech_API.FAIL_ICON); }
		@Override public ItemCameraTransforms getItemCameraTransforms() { return BLOCK_TRANSFORMS; }
		@Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
	}

	@SideOnly(Side.CLIENT)
	private static TextureAtlasSprite blockParticleSprite(World world, net.minecraft.util.math.BlockPos pos, IBlockState state, int side) {
		IIcon icon = GT_IconState.worldIcon(state.getBlock(), world, pos, side);
		if (icon == null || icon == GregTech_API.FAIL_ICON) {
			int meta = 0;
			try { meta = state.getBlock().getMetaFromState(state); } catch (RuntimeException ignored) {}
			IIcon fallback = GT_IconState.sideMetaIcon(state.getBlock(), side, meta);
			if (fallback != null) icon = fallback;
		}
		return spriteOf(icon);
	}

	@SideOnly(Side.CLIENT)
	public static boolean addDestroyEffects(World world, net.minecraft.util.math.BlockPos pos, net.minecraft.client.particle.ParticleManager manager) {
		IBlockState state = world.getBlockState(pos);
		TextureAtlasSprite sprite = blockParticleSprite(world, pos, state, 2);
		for (int x = 0; x < 4; x++) {
			for (int y = 0; y < 4; y++) {
				for (int z = 0; z < 4; z++) {
					double fx = (x + 0.5D) / 4.0D;
					double fy = (y + 0.5D) / 4.0D;
					double fz = (z + 0.5D) / 4.0D;
					net.minecraft.client.particle.ParticleDigging p = new net.minecraft.client.particle.ParticleDigging(
						world, pos.getX() + fx, pos.getY() + fy, pos.getZ() + fz,
						fx - 0.5D, fy - 0.5D, fz - 0.5D, state) {};
					p.setBlockPos(pos);
					p.setParticleTexture(sprite);
					manager.addEffect(p);
				}
			}
		}
		return true;
	}

	@SideOnly(Side.CLIENT)
	public static boolean addHitEffects(IBlockState state, World world, net.minecraft.util.math.RayTraceResult target, net.minecraft.client.particle.ParticleManager manager) {
		if (target == null || target.getBlockPos() == null) return false;
		net.minecraft.util.math.BlockPos pos = target.getBlockPos();
		EnumFacing facing = target.sideHit == null ? EnumFacing.UP : target.sideHit;
		TextureAtlasSprite sprite = blockParticleSprite(world, pos, state, facing.getIndex());
		java.util.Random rand = world.rand;
		double x = pos.getX() + rand.nextDouble() * 0.8D + 0.1D;
		double y = pos.getY() + rand.nextDouble() * 0.8D + 0.1D;
		double z = pos.getZ() + rand.nextDouble() * 0.8D + 0.1D;
		if (facing == EnumFacing.DOWN) y = pos.getY() - 0.1D;
		else if (facing == EnumFacing.UP) y = pos.getY() + 1.1D;
		else if (facing == EnumFacing.NORTH) z = pos.getZ() - 0.1D;
		else if (facing == EnumFacing.SOUTH) z = pos.getZ() + 1.1D;
		else if (facing == EnumFacing.WEST) x = pos.getX() - 0.1D;
		else if (facing == EnumFacing.EAST) x = pos.getX() + 1.1D;
		net.minecraft.client.particle.ParticleDigging p = new net.minecraft.client.particle.ParticleDigging(world, x, y, z, 0.0D, 0.0D, 0.0D, state) {};
		p.setBlockPos(pos);
		p.setParticleTexture(sprite);
		p.multiplyVelocity(0.2F);
		p.multipleParticleScaleBy(0.6F);
		manager.addEffect(p);
		return true;
	}

	static IBakedModel missing() {
		return Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getModelManager().getMissingModel();
	}
}
