package gregtechmod.common;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.common.items.GT_MetaMachine_Item;
import ic2.api.energy.tile.IEnergyAcceptor;
import ic2.api.energy.tile.IEnergyEmitter;
import ic2.api.energy.tile.IEnergySink;
import ic2.api.energy.tile.IEnergySource;
import ic2.core.block.wiring.CableType;
import ic2.core.block.wiring.TileEntityCable;
import ic2.core.item.block.ItemBlockTileEntity;
import ic2.core.item.block.ItemCable;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Dedicated-server check for phase 4. Runs only when {@code GT4_PHASE4_PROOF=true}.
 * Places an IC2 cable between a precharged GT generator and a GT machine, twice.
 */
public class GT_Phase4EnergyProof {
	private boolean placed;
	private int ticks;
	private BlockPos lvGen;
	private BlockPos lvMac;
	private BlockPos hvGen;
	private BlockPos hvSink;
	private int lvGenStart;
	private int lvMacStart;
	private int hvGenStart;
	private int hvSinkStart;

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		World world = FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
		if (world == null) return;
		try {
			if (!placed) {
				place(world);
				placed = true;
				return;
			}
			ticks++;
			if (ticks == 40 || ticks == 100 || ticks == 200) log(world, "tick" + ticks);
			boolean lv = moved(world, lvGen, lvMac, lvGenStart, lvMacStart);
			boolean hv = moved(world, hvGen, hvSink, hvGenStart, hvSinkStart);
			if (lv && hv) {
				log(world, "pass");
				GT_Mod.logger.info("GT4 phase4 proof passed lv=true hv=true");
				FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
			} else if (ticks >= 400) {
				log(world, "fail");
				GT_Mod.logger.error("GT4 phase4 proof failed lv={} hv={}", Boolean.valueOf(lv), Boolean.valueOf(hv));
				FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
			}
		} catch (Throwable e) {
			GT_Mod.logger.error("GT4 phase4 proof crashed", e);
			FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
		}
	}

	private void place(World world) {
		int y = world.getTopSolidOrLiquidBlock(new BlockPos(8, 0, 8)).getY() + 1;
		lvGen = new BlockPos(8, y, 8);
		BlockPos lvCable = new BlockPos(9, y, 8);
		lvMac = new BlockPos(10, y, 8);
		placeMachine(world, lvGen, 35);
		placeCable(world, lvCable, CableType.tin);
		placeMachine(world, lvMac, 50);
		charge(world, lvGen, 100000);

		// Fresh column. Plasma emits only on its front. AESU accepts every side except its front.
		// Cable sits east of the plasma and west of the AESU, so both fronts face east.
		hvGen = new BlockPos(8, 200, 80);
		BlockPos hvCable = new BlockPos(9, 200, 80);
		hvSink = new BlockPos(10, 200, 80);
		placeMachine(world, hvGen, 37);
		placeCable(world, hvCable, CableType.glass);
		placeMachine(world, hvSink, 100);
		((BaseMetaTileEntity) world.getTileEntity(hvGen)).setFrontFacing((byte) 5);
		((BaseMetaTileEntity) world.getTileEntity(hvSink)).setFrontFacing((byte) 5);
		charge(world, hvGen, 100000);
		TileEntity cable = world.getTileEntity(hvCable);
		TileEntity gen = world.getTileEntity(hvGen);
		TileEntity sink = world.getTileEntity(hvSink);
		GT_Mod.logger.info("GT4 phase4 hv facing gen={} sink={} emitsEast={} acceptsWest={}",
				Byte.valueOf(((BaseMetaTileEntity) gen).getFrontFacing()),
				Byte.valueOf(((BaseMetaTileEntity) sink).getFrontFacing()),
				Boolean.valueOf(gen instanceof IEnergySource && cable instanceof IEnergyAcceptor && ((IEnergySource) gen).emitsEnergyTo((IEnergyAcceptor) cable, EnumFacing.EAST)),
				Boolean.valueOf(sink instanceof IEnergySink && cable instanceof IEnergyEmitter && ((IEnergySink) sink).acceptsEnergyFrom((IEnergyEmitter) cable, EnumFacing.WEST)));

		lvGenStart = stored(world, lvGen);
		lvMacStart = stored(world, lvMac);
		hvGenStart = stored(world, hvGen);
		hvSinkStart = stored(world, hvSink);
		GT_Mod.logger.info("GT4 phase4 proof placed lvGen={} lvCable={} lvMac={} hvGen={} hvCable={} hvSink={}",
				describe(world, lvGen), describe(world, lvCable), describe(world, lvMac),
				describe(world, hvGen), describe(world, hvCable), describe(world, hvSink));
		GT_Mod.logger.info("GT4 phase4 proof start lvGenEU={} lvMacEU={} hvGenEU={} hvSinkEU={}",
				Integer.valueOf(lvGenStart), Integer.valueOf(lvMacStart), Integer.valueOf(hvGenStart), Integer.valueOf(hvSinkStart));
	}

	private static void placeMachine(World world, BlockPos pos, int meta) {
		world.setBlockToAir(pos);
		ItemStack stack = new ItemStack(GregTech_API.sBlockList[1], 1, meta);
		GT_MetaMachine_Item item = (GT_MetaMachine_Item) stack.getItem();
		boolean placed = item.placeBlockAt(stack, null, world, pos, EnumFacing.UP, 0.5F, 0.5F, 0.5F, GregTech_API.sBlockList[1].getDefaultState());
		if (!placed) throw new IllegalStateException("machine " + meta + " did not place at " + pos);
	}

	private static void placeCable(World world, BlockPos pos, CableType type) {
		world.setBlockToAir(pos);
		TileEntityCable cable = TileEntityCable.delegate(type, 0);
		ItemStack stack = ItemCable.getCable(type, 0);
		FakePlayer player = new FakePlayer((WorldServer) world, new GameProfile(UUID.nameUUIDFromBytes("GT4Phase4".getBytes(StandardCharsets.UTF_8)), "GT4Phase4"));
		boolean placed = ItemBlockTileEntity.placeTeBlock(stack, player, world, pos, EnumFacing.DOWN, cable);
		TileEntity tile = world.getTileEntity(pos);
		GT_Mod.logger.info("GT4 phase4 cable type={} placed={} tile={} loss={} breakdown={}",
				type.name(), Boolean.valueOf(placed),
				tile == null ? "null" : tile.getClass().getName(),
				tile instanceof TileEntityCable ? Double.valueOf(((TileEntityCable) tile).getConductionLoss()) : "n/a",
				tile instanceof TileEntityCable ? Double.valueOf(((TileEntityCable) tile).getConductorBreakdownEnergy()) : "n/a");
		if (!(tile instanceof TileEntityCable)) throw new IllegalStateException("cable tile missing at " + pos);
	}

	private static void charge(World world, BlockPos pos, int eu) {
		TileEntity tile = world.getTileEntity(pos);
		if (!(tile instanceof BaseMetaTileEntity)) throw new IllegalStateException("not a GT tile at " + pos);
		((BaseMetaTileEntity) tile).setStoredEU(eu);
	}

	private static int stored(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof BaseMetaTileEntity) return ((BaseMetaTileEntity) tile).getStoredEU();
		return -1;
	}

	private static boolean moved(World world, BlockPos source, BlockPos sink, int sourceStart, int sinkStart) {
		int sourceNow = stored(world, source);
		int sinkNow = stored(world, sink);
		return sourceNow >= 0 && sinkNow >= 0 && sourceNow < sourceStart && sinkNow > sinkStart;
	}

	private void log(World world, String tag) {
		GT_Mod.logger.info("GT4 phase4 {} lv gen {} -> {} mac {} -> {} offered={} demanded={} sourceTier={} sinkTier={} genEnet={} macEnet={}",
				tag,
				Integer.valueOf(lvGenStart), Integer.valueOf(stored(world, lvGen)),
				Integer.valueOf(lvMacStart), Integer.valueOf(stored(world, lvMac)),
				Double.valueOf(offered(world, lvGen)), Double.valueOf(demanded(world, lvMac)),
				Integer.valueOf(sourceTier(world, lvGen)), Integer.valueOf(sinkTier(world, lvMac)),
				Boolean.valueOf(added(world, lvGen)), Boolean.valueOf(added(world, lvMac)));
		GT_Mod.logger.info("GT4 phase4 {} hv gen {} -> {} sink {} -> {} offered={} demanded={} sourceTier={} sinkTier={} genEnet={} sinkEnet={}",
				tag,
				Integer.valueOf(hvGenStart), Integer.valueOf(stored(world, hvGen)),
				Integer.valueOf(hvSinkStart), Integer.valueOf(stored(world, hvSink)),
				Double.valueOf(offered(world, hvGen)), Double.valueOf(demanded(world, hvSink)),
				Integer.valueOf(sourceTier(world, hvGen)), Integer.valueOf(sinkTier(world, hvSink)),
				Boolean.valueOf(added(world, hvGen)), Boolean.valueOf(added(world, hvSink)));
	}

	private static double offered(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return tile instanceof IEnergySource ? ((IEnergySource) tile).getOfferedEnergy() : -1;
	}

	private static double demanded(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return tile instanceof IEnergySink ? ((IEnergySink) tile).getDemandedEnergy() : -1;
	}

	private static int sourceTier(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return tile instanceof IEnergySource ? ((IEnergySource) tile).getSourceTier() : -1;
	}

	private static int sinkTier(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return tile instanceof IEnergySink ? ((IEnergySink) tile).getSinkTier() : -1;
	}

	private static boolean added(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return tile instanceof BaseMetaTileEntity && ((BaseMetaTileEntity) tile).isAddedToEnergyNet();
	}

	private static String describe(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return pos + " block=" + world.getBlockState(pos).getBlock().getRegistryName()
				+ " tile=" + (tile == null ? "null" : tile.getClass().getName());
	}
}
