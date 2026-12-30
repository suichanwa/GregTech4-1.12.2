package gregtechmod.common;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.items.GT_CoolantCell_Item;
import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.api.metatileentity.BaseMetaTileEntityIC;
import gregtechmod.common.items.GT_MetaMachine_Item;
import ic2.api.energy.tile.IEnergySource;
import ic2.core.block.reactor.tileentity.TileEntityNuclearReactorElectric;
import ic2.core.block.wiring.CableType;
import ic2.core.block.wiring.TileEntityCable;
import ic2.core.item.block.ItemBlockTileEntity;
import ic2.core.item.block.ItemCable;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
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
 * Dedicated-server check for phase 7. Runs only when {@code GT4_PHASE7_PROOF=true}.
 * An anvil combines two damaged iron hammers. A cold GT coolant cell is accepted
 * by the reactor slot and a warm one is not. An IC2 cable delivers EU, and the
 * tier argument stays the source tier after the cable has dropped the packet
 * below the next IC2 tier boundary.
 */
public class GT_Phase7Proof {
	private static final int IRON_CABLES = 22;

	private boolean placed;
	private int ticks;
	private boolean anvilOk;
	private boolean reactorOk;
	private BlockPos thermalGen;
	private BlockPos thermalSink;
	private BlockPos plasmaGen;
	private BlockPos plasmaSink;
	private int thermalStart = -1;
	private int thermalSinkStart = -1;
	private int plasmaStart = -1;
	private int plasmaSinkStart = -1;
	private int thermalTier = -1;
	private int plasmaTier = -1;

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		World world = FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
		if (world == null) return;
		try {
			if (!placed) {
				anvilOk = testAnvil(world);
				reactorOk = testReactor();
				placeEnergy(world);
				placed = true;
				GT_Mod.logger.info("GT4 phase7 setup anvil={} reactor={}", Boolean.valueOf(anvilOk), Boolean.valueOf(reactorOk));
				return;
			}
			ticks++;
			boolean energyOk = energyPassed(world);
			if (ticks == 40 || ticks == 100 || ticks == 200) logEnergy(world, "tick" + ticks);
			if (anvilOk && reactorOk && energyOk) {
				logEnergy(world, "pass");
				GT_Mod.logger.info("GT4 phase7 proof passed anvil=true reactor=true energy=true");
				FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
			} else if (ticks >= 400) {
				logEnergy(world, "fail");
				GT_Mod.logger.error("GT4 phase7 proof failed anvil={} reactor={} energy={}",
						Boolean.valueOf(anvilOk), Boolean.valueOf(reactorOk), Boolean.valueOf(energyOk));
				FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
			}
		} catch (Throwable e) {
			GT_Mod.logger.error("GT4 phase7 proof crashed", e);
			FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
		}
	}

	private boolean testAnvil(World world) {
		int y = world.getTopSolidOrLiquidBlock(new BlockPos(8, 0, 8)).getY();
		BlockPos pos = new BlockPos(8, y, 8);
		world.setBlockState(pos, Blocks.ANVIL.getDefaultState());
		FakePlayer player = new FakePlayer((WorldServer) world, new GameProfile(UUID.nameUUIDFromBytes("GT4Phase7".getBytes(StandardCharsets.UTF_8)), "GT4Phase7"));
		player.setPosition(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
		ItemStack hammer = new ItemStack(GregTech_API.sItemList[73]);
		if (hammer.isEmpty()) throw new IllegalStateException("iron hammer missing");
		ItemStack left = hammer.copy();
		ItemStack right = hammer.copy();
		left.setItemDamage(40);
		right.setItemDamage(40);
		int max = left.getMaxDamage();
		ContainerRepair container = new ContainerRepair(player.inventory, world, pos, player);
		container.getSlot(0).putStack(left);
		container.getSlot(1).putStack(right);
		container.updateRepairOutput();
		ItemStack out = container.getSlot(2).getStack();
		int damage = out == null || out.isEmpty() ? -1 : out.getItemDamage();
		boolean ok = damage >= 0 && damage < 40 && out.getItem() == hammer.getItem();
		GT_Mod.logger.info("GT4 phase7 anvil inDamage=40 max={} outDamage={} outItem={} cost={} passed={}",
				Integer.valueOf(max), Integer.valueOf(damage),
				out == null || out.isEmpty() ? "empty" : String.valueOf(out.getItem().getRegistryName()),
				Integer.valueOf(container.maximumCost), Boolean.valueOf(ok));
		return ok;
	}

	private boolean testReactor() {
		ItemStack cold = new ItemStack(GregTech_API.sItemList[34]);
		if (cold.isEmpty() || !(cold.getItem() instanceof GT_CoolantCell_Item)) {
			throw new IllegalStateException("coolant cell missing");
		}
		ItemStack warm = cold.copy();
		NBTTagCompound tag = new NBTTagCompound();
		tag.setInteger("heat", 1000);
		warm.setTagCompound(tag);
		TileEntityNuclearReactorElectric reactor = new TileEntityNuclearReactorElectric();
		boolean coldAccepts = reactor.reactorSlot.accepts(cold);
		boolean warmAccepts = reactor.reactorSlot.accepts(warm);
		boolean coldUseful = reactor.isUsefulItem(cold, true);
		boolean warmUseful = reactor.isUsefulItem(warm, true);
		boolean warmKept = reactor.isUsefulItem(warm, false);
		int coldHeat = ((GT_CoolantCell_Item) cold.getItem()).getHeatStored(cold);
		int warmHeat = ((GT_CoolantCell_Item) warm.getItem()).getHeatStored(warm);
		boolean ok = coldAccepts && !warmAccepts && coldUseful && !warmUseful;
		GT_Mod.logger.info("GT4 phase7 reactor coldHeat={} warmHeat={} coldAccepts={} warmAccepts={} coldUseful={} warmUseful={} warmKeptOnDropCheck={} passed={}",
				Integer.valueOf(coldHeat), Integer.valueOf(warmHeat),
				Boolean.valueOf(coldAccepts), Boolean.valueOf(warmAccepts),
				Boolean.valueOf(coldUseful), Boolean.valueOf(warmUseful),
				Boolean.valueOf(warmKept), Boolean.valueOf(ok));
		return ok;
	}

	private void placeEnergy(World world) {
		int y = world.getTopSolidOrLiquidBlock(new BlockPos(8, 0, 40)).getY() + 1;
		thermalGen = new BlockPos(8, y, 40);
		thermalSink = new BlockPos(9 + IRON_CABLES, y, 40);
		for (int i = 0; i <= IRON_CABLES + 1; i++) world.setBlockToAir(new BlockPos(8 + i, y, 40));
		placeMachine(world, thermalGen, 35);
		for (int i = 1; i <= IRON_CABLES; i++) placeCable(world, new BlockPos(8 + i, y, 40), CableType.iron);
		placeMachine(world, thermalSink, 50);
		charge(world, thermalGen, 100000);
		thermalTier = sourceTier(world, thermalGen);
		thermalStart = stored(world, thermalGen);
		thermalSinkStart = stored(world, thermalSink);

		plasmaGen = new BlockPos(8, 200, 80);
		BlockPos plasmaCable = new BlockPos(9, 200, 80);
		plasmaSink = new BlockPos(10, 200, 80);
		placeMachine(world, plasmaGen, 37);
		placeCable(world, plasmaCable, CableType.glass);
		placeMachine(world, plasmaSink, 100);
		((BaseMetaTileEntity) world.getTileEntity(plasmaGen)).setFrontFacing((byte) 5);
		((BaseMetaTileEntity) world.getTileEntity(plasmaSink)).setFrontFacing((byte) 5);
		charge(world, plasmaGen, 500000);
		plasmaTier = sourceTier(world, plasmaGen);
		plasmaStart = stored(world, plasmaGen);
		plasmaSinkStart = stored(world, plasmaSink);
		GT_Mod.logger.info("GT4 phase7 energy placed thermalTier={} plasmaTier={} ironCables={} thermalEU={} plasmaEU={}",
				Integer.valueOf(thermalTier), Integer.valueOf(plasmaTier), Integer.valueOf(IRON_CABLES),
				Integer.valueOf(thermalStart), Integer.valueOf(plasmaStart));
	}

	private boolean energyPassed(World world) {
		boolean thermalMoved = stored(world, thermalGen) < thermalStart && stored(world, thermalSink) > thermalSinkStart;
		boolean plasmaMoved = stored(world, plasmaGen) < plasmaStart && stored(world, plasmaSink) > plasmaSinkStart;
		boolean thermalTierKept = false;
		boolean plasmaTierKept = false;
		synchronized (BaseMetaTileEntityIC.PHASE7_INJECTS) {
			for (int i = 0; i < BaseMetaTileEntityIC.PHASE7_INJECTS.size(); i++) {
				BaseMetaTileEntityIC.Phase7Inject inject = BaseMetaTileEntityIC.PHASE7_INJECTS.get(i);
				if (inject.tierArg == thermalTier && inject.tierArg != inject.tierFromAmount) thermalTierKept = true;
				if (inject.tierArg == plasmaTier && plasmaTier > thermalTier) plasmaTierKept = true;
			}
		}
		return thermalMoved && plasmaMoved && thermalTierKept && plasmaTierKept;
	}

	private void logEnergy(World world, String tag) {
		GT_Mod.logger.info("GT4 phase7 {} thermal {} -> {} sink {} -> {} tier={} plasma {} -> {} sink {} -> {} tier={} injects={}",
				tag,
				Integer.valueOf(thermalStart), Integer.valueOf(stored(world, thermalGen)),
				Integer.valueOf(thermalSinkStart), Integer.valueOf(stored(world, thermalSink)),
				Integer.valueOf(thermalTier),
				Integer.valueOf(plasmaStart), Integer.valueOf(stored(world, plasmaGen)),
				Integer.valueOf(plasmaSinkStart), Integer.valueOf(stored(world, plasmaSink)),
				Integer.valueOf(plasmaTier),
				Integer.valueOf(BaseMetaTileEntityIC.PHASE7_INJECTS.size()));
		synchronized (BaseMetaTileEntityIC.PHASE7_INJECTS) {
			int n = BaseMetaTileEntityIC.PHASE7_INJECTS.size();
			int from = Math.max(0, n - 4);
			for (int i = from; i < n; i++) {
				BaseMetaTileEntityIC.Phase7Inject inject = BaseMetaTileEntityIC.PHASE7_INJECTS.get(i);
				GT_Mod.logger.info("GT4 phase7 inject[{}] amount={} voltage={} tierArg={} tierFromAmount={}",
						Integer.valueOf(i), Double.valueOf(inject.amount), Double.valueOf(inject.voltage),
						Integer.valueOf(inject.tierArg), Integer.valueOf(inject.tierFromAmount));
			}
		}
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
		FakePlayer player = new FakePlayer((WorldServer) world, new GameProfile(UUID.nameUUIDFromBytes("GT4Phase7".getBytes(StandardCharsets.UTF_8)), "GT4Phase7"));
		ItemBlockTileEntity.placeTeBlock(stack, player, world, pos, EnumFacing.DOWN, cable);
		TileEntity tile = world.getTileEntity(pos);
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

	private static int sourceTier(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return tile instanceof IEnergySource ? ((IEnergySource) tile).getSourceTier() : -1;
	}
}
