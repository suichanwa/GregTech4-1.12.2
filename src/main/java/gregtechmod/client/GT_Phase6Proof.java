package gregtechmod.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.interfaces.IGregTechTileEntity;
import gregtechmod.api.metatileentity.implementations.GT_MetaTileEntity_BasicMachine;
import gregtechmod.common.blocks.GT_BlockMetaID_Machine;
import gregtechmod.common.items.GT_MetaMachine_Item;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import gregtechmod.compat.net.minecraft.util.IIcon;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Client proof for phase 6. Runs only when GT4_PHASE6_PROOF=true.
 * Opens the GregTech creative tab, places a macerator, and opens its GUI.
 */
public final class GT_Phase6Proof {
	private static final int MACERATOR_ID = 50;
	private int ticks;
	private int wait;
	private boolean launched;
	private volatile boolean failed;
	private String creativeShot;
	private String machineShot;
	private String guiShot;
	private volatile BlockPos machinePos;
	private Step step = Step.MENU;

	private enum Step { MENU, WAIT_PLAYER, CREATIVE, CREATIVE_WAIT, PLACE, TILE, MACHINE_WAIT, GUI, GUI_WAIT, DONE }

	@SubscribeEvent
	public void tick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || failed || step == Step.DONE) return;
		Minecraft mc = Minecraft.getMinecraft();
		ticks++;
		try {
			if (mc.gameSettings != null) mc.gameSettings.pauseOnLostFocus = false;
			switch (step) {
			case MENU:
				if (!launched && mc.currentScreen instanceof GuiMainMenu) {
					launched = true;
					WorldSettings settings = new WorldSettings(41644L, GameType.CREATIVE, false, false, WorldType.FLAT);
					settings.enableCommands();
					mc.launchIntegratedServer("phase6proof", "phase6proof", settings);
					GT_Mod.logger.info("GT4 phase6 proof launching phase6proof");
				}
				if (mc.player != null && mc.world != null) step = Step.WAIT_PLAYER;
				break;
			case WAIT_PLAYER:
				if (mc.player == null || mc.world == null) break;
				step = Step.CREATIVE;
				break;
			case CREATIVE:
				logLapotron();
				mc.displayGuiScreen(new GuiContainerCreative(mc.player));
				selectTab(mc);
				step = Step.CREATIVE_WAIT;
				wait = 0;
				break;
			case CREATIVE_WAIT:
				wait++;
				break;
			case PLACE:
				if (mc.currentScreen != null) mc.displayGuiScreen(null);
				requestPlace(mc);
				step = Step.TILE;
				wait = 0;
				break;
			case TILE:
				wait++;
				if (machinePos == null) {
					if (wait > 200) fail("place did not report a position");
					break;
				}
				if (wait < 40) break;
				if (!iconsDiffer(mc)) {
					if (wait > 200) fail("front texture matches the side texture");
					break;
				}
				step = Step.MACHINE_WAIT;
				wait = 0;
				break;
			case MACHINE_WAIT:
				wait++;
				break;
			case GUI:
				mc.player.openGui(GregTech_API.gregtechmod, 131, mc.world, machinePos.getX(), machinePos.getY(), machinePos.getZ());
				step = Step.GUI_WAIT;
				wait = 0;
				break;
			case GUI_WAIT:
				wait++;
				if (wait < 20) break;
				String gui = mc.currentScreen == null ? "null" : mc.currentScreen.getClass().getName();
				if (mc.currentScreen == null || !gui.contains("Macerator")) {
					fail("gui did not stay open: " + gui);
					break;
				}
				step = Step.DONE;
				break;
			default:
				break;
			}
			if (ticks > 2400 && step != Step.DONE) fail("timed out in " + step);
		} catch (Throwable e) {
			fail(e.toString());
			GT_Mod.logger.error("GT4 phase6 proof crashed", e);
		}
	}

	@SubscribeEvent
	public void render(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.END || failed) return;
		Minecraft mc = Minecraft.getMinecraft();
		if (step == Step.CREATIVE_WAIT && wait >= 10 && creativeShot == null && mc.currentScreen instanceof GuiContainerCreative) {
			creativeShot = shot(mc, "phase6-creative.png");
			GT_Mod.logger.info("GT4 phase6 creative screenshot {}", creativeShot);
			step = Step.PLACE;
		} else if (step == Step.MACHINE_WAIT && wait >= 5 && machineShot == null && mc.currentScreen == null) {
			machineShot = shot(mc, "phase6-machine.png");
			GT_Mod.logger.info("GT4 phase6 machine screenshot {}", machineShot);
			step = Step.GUI;
		} else if (step == Step.DONE && guiShot == null) {
			guiShot = shot(mc, "phase6-gui.png");
			GT_Mod.logger.info("GT4 phase6 proof passed lapotron=\"Lapotron Pack\" creative={} machine={} gui={} screen={}", creativeShot, machineShot, guiShot, mc.currentScreen == null ? "null" : mc.currentScreen.getClass().getName());
			mc.shutdown();
		}
	}

	private void logLapotron() {
		Item lapotron = null;
		for (Item item : Item.REGISTRY) {
			if ("item.Lapotronpack".equals(item.getUnlocalizedName())) {
				lapotron = item;
				break;
			}
		}
		if (lapotron == null) throw new IllegalStateException("Lapotronpack item is not registered");
		ItemStack stack = new ItemStack(lapotron);
		String shown = stack.getDisplayName();
		String translated = I18n.translateToLocal("item.Lapotronpack.name");
		IIcon icon = GT_ModelEvents.iconOf(stack);
		boolean present = icon instanceof GT_SpriteIcon && ((GT_SpriteIcon) icon).filePresent;
		NonNullList<ItemStack> tab = NonNullList.create();
		GregTech_API.TAB_GREGTECH.displayAllRelevantItems(tab);
		int real = 0;
		int missing = 0;
		for (ItemStack entry : tab) {
			IIcon face = GT_ModelEvents.iconOf(entry);
			if (face instanceof GT_SpriteIcon && ((GT_SpriteIcon) face).filePresent) real++;
			else missing++;
		}
		GT_Mod.logger.info("GT4 phase6 lapotron name=\"{}\" translated=\"{}\" icon={} file={} creativeReal={} creativeMissing={}", shown, translated, icon == null ? "null" : icon.getIconName(), present, real, missing);
		if (!"Lapotron Pack".equals(shown) || !"Lapotron Pack".equals(translated)) throw new IllegalStateException("Lapotron name is " + shown);
		if (!present) throw new IllegalStateException("Lapotron texture file was not found for " + (icon == null ? "null" : icon.getIconName()));
	}

	private void selectTab(Minecraft mc) throws Exception {
		if (!(mc.currentScreen instanceof GuiContainerCreative)) return;
		Method method = GuiContainerCreative.class.getDeclaredMethod("setCurrentCreativeTab", CreativeTabs.class);
		method.setAccessible(true);
		method.invoke(mc.currentScreen, GregTech_API.TAB_GREGTECH);
		Field page = GuiContainerCreative.class.getDeclaredField("tabPage");
		page.setAccessible(true);
		page.setInt(null, GregTech_API.TAB_GREGTECH.getTabPage());
	}

	private void requestPlace(Minecraft mc) {
		final IntegratedServer server = mc.getIntegratedServer();
		if (server == null) throw new IllegalStateException("no integrated server");
		server.addScheduledTask(new Runnable() {
			@Override public void run() {
				try {
					place(server);
				} catch (Throwable e) {
					GT_Mod.logger.error("GT4 phase6 place failed", e);
					fail(String.valueOf(e));
				}
			}
		});
	}

	private void place(IntegratedServer server) {
		EntityPlayerMP player = server.getPlayerList().getPlayers().get(0);
		World world = player.world;
		player.rotationYaw = 0.0F;
		player.rotationPitch = 20.0F;
		BlockPos pos = new BlockPos(player.posX, player.posY, player.posZ).south(3);
		Block machineBlock = GregTech_API.sBlockList[1];
		Item item = Item.getItemFromBlock(machineBlock);
		ItemStack stack = new ItemStack(item, 1, MACERATOR_ID);
		IBlockState state = machineBlock.getDefaultState();
		boolean placed = ((GT_MetaMachine_Item) item).placeBlockAt(stack, player, world, pos, EnumFacing.UP, 0.5F, 1.0F, 0.5F, state);
		TileEntity tile = world.getTileEntity(pos);
		if (!placed || !(tile instanceof IGregTechTileEntity)) throw new IllegalStateException("macerator place failed tile=" + tile);
		IGregTechTileEntity machine = (IGregTechTileEntity) tile;
		if (machine.getMetaTileEntity() instanceof GT_MetaTileEntity_BasicMachine) {
			((GT_MetaTileEntity_BasicMachine) machine.getMetaTileEntity()).mMainFacing = EnumFacing.NORTH.getIndex();
		}
		machine.setFrontFacing((byte) EnumFacing.NORTH.getIndex());
		BlockPos stand = pos.north(4);
		player.setPositionAndUpdate(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
		player.rotationYaw = 0.0F;
		player.rotationPitch = 18.0F;
		machinePos = pos;
		GT_Mod.logger.info("GT4 phase6 placed macerator at {} facing={}", pos, machine.getFrontFacing());
	}

	private boolean iconsDiffer(Minecraft mc) {
		Block machineBlock = GregTech_API.sBlockList[1];
		if (!(machineBlock instanceof GT_BlockMetaID_Machine) || mc.world.getTileEntity(machinePos) == null) return false;
		GT_BlockMetaID_Machine block = (GT_BlockMetaID_Machine) machineBlock;
		IIcon front = block.getIcon(mc.world, machinePos.getX(), machinePos.getY(), machinePos.getZ(), EnumFacing.NORTH.getIndex());
		IIcon side = block.getIcon(mc.world, machinePos.getX(), machinePos.getY(), machinePos.getZ(), EnumFacing.WEST.getIndex());
		String frontName = front == null ? "null" : front.getIconName();
		String sideName = side == null ? "null" : side.getIconName();
		boolean frontFile = front instanceof GT_SpriteIcon && ((GT_SpriteIcon) front).filePresent;
		boolean sideFile = side instanceof GT_SpriteIcon && ((GT_SpriteIcon) side).filePresent;
		if (frontName.equals(sideName) || !frontFile || !sideFile) return false;
		GT_Mod.logger.info("GT4 phase6 facing front={} side={}", frontName, sideName);
		return true;
	}

	private static String shot(Minecraft mc, String name) {
		ScreenShotHelper.saveScreenshot(mc.mcDataDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
		return new java.io.File(new java.io.File(mc.mcDataDir, "screenshots"), name).getPath();
	}

	private void fail(String message) {
		if (failed) return;
		failed = true;
		GT_Mod.logger.error("GT4 phase6 proof failed: {}", message);
		Minecraft.getMinecraft().shutdown();
	}
}
