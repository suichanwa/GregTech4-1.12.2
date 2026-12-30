package gregtechmod.common;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.Materials;
import gregtechmod.api.enums.OrePrefixes;
import gregtechmod.api.metatileentity.BaseMetaPipeEntity;
import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.api.metatileentity.implementations.GT_MetaPipeEntity_Fluid;
import gregtechmod.api.metatileentity.implementations.GT_MetaTileEntity_BasicTank;
import gregtechmod.api.util.GT_CoverBehavior;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.common.items.GT_MetaMachine_Item;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Dedicated-server check for phase 5. Runs only when {@code GT4_PHASE5_PROOF=true}.
 * First boot places a macerator, an item pipe, a fluid pipe, and a cover, then saves.
 * Second boot reads the cover back from the world.
 */
public class GT_Phase5Proof {
	private static final File MARKER = new File("phase5-cover.txt");

	private boolean placed;
	private boolean finished;
	private int ticks;
	private BlockPos macerator;
	private BlockPos itemPipe;
	private BlockPos chest;
	private BlockPos fluidPipe;
	private BlockPos tank;
	private int macInStart;
	private int macOutStart;
	private int pipeStart;
	private int chestStart;
	private int fluidStart;
	private int tankStart;

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (finished || event.phase != TickEvent.Phase.END) return;
		World world = FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
		if (world == null) return;
		try {
			if (MARKER.isFile()) {
				verifyRestart(world);
				return;
			}
			if (!placed) {
				place(world);
				placed = true;
				return;
			}
			ticks++;
			boolean mac = maceratorDone(world);
			boolean items = itemsDone(world);
			boolean fluid = fluidDone(world);
			if (ticks == 40 || ticks == 200 || ticks == 400) log(world, "tick" + ticks);
			if (mac && items && fluid) {
				log(world, "pass");
				BaseMetaTileEntity host = tile(world, macerator);
				int coverId = host.getCoverIDAtSide((byte) 1);
				GT_CoverBehavior behavior = GregTech_API.getCoverBehavior(coverId);
				Files.write(MARKER.toPath(), (macerator.getX() + "," + macerator.getY() + "," + macerator.getZ() + "," + coverId + "," + behavior.getClass().getName()).getBytes(StandardCharsets.UTF_8));
				GT_Mod.logger.info("GT4 phase5 proof passed");
				finished = true;
				FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
			} else if (ticks >= 600) {
				log(world, "fail");
				GT_Mod.logger.error("GT4 phase5 proof failed mac={} items={} fluid={}", Boolean.valueOf(mac), Boolean.valueOf(items), Boolean.valueOf(fluid));
				FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
			}
		} catch (Throwable e) {
			GT_Mod.logger.error("GT4 phase5 proof crashed", e);
			FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
		}
	}

	private void place(World world) throws Exception {
		macerator = new BlockPos(8, 200, 8);
		BlockPos breaker = new BlockPos(8, 200, 12);
		itemPipe = new BlockPos(12, 200, 8);
		chest = new BlockPos(13, 200, 8);
		fluidPipe = new BlockPos(8, 200, 16);
		tank = new BlockPos(9, 200, 16);
		for (BlockPos pos : new BlockPos[] {macerator, breaker, itemPipe, chest, fluidPipe, tank}) {
			world.setBlockToAir(pos);
		}

		placeMachine(world, macerator, 50);
		BaseMetaTileEntity mac = tile(world, macerator);
		mac.setStoredEU(100000);
		mac.setInventorySlotContents(0, new ItemStack(Blocks.COBBLESTONE, 1));
		ItemStack plate = GT_OreDictUnificator.get(OrePrefixes.plate, Materials.Iron, 1L);
		if (plate == null || plate.isEmpty()) throw new IllegalStateException("iron plate missing");
		mac.setCoverItemAtSide((byte) 1, plate);
		int coverId = mac.getCoverIDAtSide((byte) 1);
		GT_CoverBehavior behavior = GregTech_API.getCoverBehavior(coverId);
		GT_Mod.logger.info("GT4 phase5 cover id={} behavior={}", Integer.valueOf(coverId), behavior.getClass().getName());

		placeMachine(world, breaker, 35);
		BaseMetaTileEntity broken = tile(world, breaker);
		// Breaking the block invalidates the tile, so the meta has to be read first.
		Object meta = broken.getMetaTileEntity();
		String metaName = meta == null ? "null" : meta.getClass().getName();
		boolean removed = world.setBlockToAir(breaker);
		TileEntity after = world.getTileEntity(breaker);
		GT_Mod.logger.info("GT4 phase5 place meta={} break={} tile={}", metaName, Boolean.valueOf(removed), after == null ? "null" : after.getClass().getName());
		if (meta == null || !removed || after != null) throw new IllegalStateException("place/break failed");

		placeMachine(world, itemPipe, 1900);
		world.setBlockState(chest, Blocks.CHEST.getDefaultState());
		if (!(world.getTileEntity(chest) instanceof TileEntityChest)) throw new IllegalStateException("chest missing");
		tilePipe(world, itemPipe).setInventorySlotContents(0, new ItemStack(Items.STICK, 1));

		placeMachine(world, fluidPipe, 1800);
		placeMachine(world, tank, 30);
		GT_MetaPipeEntity_Fluid pipeFluid = (GT_MetaPipeEntity_Fluid) tilePipe(world, fluidPipe).getMetaTileEntity();
		pipeFluid.mFluid = new FluidStack(FluidRegistry.WATER, 1000);

		macInStart = countSlot(mac, 0);
		macOutStart = countSlot(mac, 2);
		pipeStart = countSlot(tilePipe(world, itemPipe), 0);
		chestStart = countChest(world);
		fluidStart = pipeFluid.getFluidAmount();
		tankStart = ((GT_MetaTileEntity_BasicTank) tile(world, tank).getMetaTileEntity()).getFluidAmount();
		GT_Mod.logger.info("GT4 phase5 start macIn={} macOut={} pipe={} chest={} fluid={} tank={}",
				Integer.valueOf(macInStart), Integer.valueOf(macOutStart), Integer.valueOf(pipeStart),
				Integer.valueOf(chestStart), Integer.valueOf(fluidStart), Integer.valueOf(tankStart));
	}

	private void verifyRestart(World world) throws Exception {
		String text = new String(Files.readAllBytes(MARKER.toPath()), StandardCharsets.UTF_8).trim();
		String[] parts = text.split(",");
		BlockPos pos = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
		int saved = Integer.parseInt(parts[3]);
		String savedBehavior = parts[4];
		TileEntity raw = world.getTileEntity(pos);
		if (!(raw instanceof BaseMetaTileEntity)) throw new IllegalStateException("cover host missing " + raw);
		BaseMetaTileEntity host = (BaseMetaTileEntity) raw;
		int id = host.getCoverIDAtSide((byte) 1);
		GT_CoverBehavior behavior = GregTech_API.getCoverBehavior(id);
		boolean pass = id == saved && id != 0 && behavior.getClass().getName().equals(savedBehavior);
		GT_Mod.logger.info("GT4 phase5 cover restart id={} behavior={} savedId={} savedBehavior={} pass={}",
				Integer.valueOf(id), behavior.getClass().getName(), Integer.valueOf(saved), savedBehavior, Boolean.valueOf(pass));
		if (pass) GT_Mod.logger.info("GT4 phase5 cover restart passed");
		else GT_Mod.logger.error("GT4 phase5 cover restart failed");
		finished = true;
		FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
	}

	private void log(World world, String tag) {
		GT_Mod.logger.info("GT4 phase5 {} macIn {} -> {} macOut {} -> {} pipe {} -> {} chest {} -> {} fluid {} -> {} tank {} -> {}",
				tag,
				Integer.valueOf(macInStart), Integer.valueOf(countSlot(tile(world, macerator), 0)),
				Integer.valueOf(macOutStart), Integer.valueOf(countSlot(tile(world, macerator), 2)),
				Integer.valueOf(pipeStart), Integer.valueOf(countSlot(tilePipe(world, itemPipe), 0)),
				Integer.valueOf(chestStart), Integer.valueOf(countChest(world)),
				Integer.valueOf(fluidStart), Integer.valueOf(fluidAmount(world)),
				Integer.valueOf(tankStart), Integer.valueOf(tankAmount(world)));
	}

	private boolean maceratorDone(World world) {
		return countSlot(tile(world, macerator), 0) < macInStart && countSlot(tile(world, macerator), 2) > macOutStart;
	}

	private boolean itemsDone(World world) {
		return countSlot(tilePipe(world, itemPipe), 0) < pipeStart && countChest(world) > chestStart;
	}

	private boolean fluidDone(World world) {
		return fluidAmount(world) < fluidStart && tankAmount(world) > tankStart;
	}

	private int fluidAmount(World world) {
		return ((GT_MetaPipeEntity_Fluid) tilePipe(world, fluidPipe).getMetaTileEntity()).getFluidAmount();
	}

	private int tankAmount(World world) {
		return ((GT_MetaTileEntity_BasicTank) tile(world, tank).getMetaTileEntity()).getFluidAmount();
	}

	private static int countChest(World world) {
		TileEntity tile = world.getTileEntity(new BlockPos(13, 200, 8));
		if (!(tile instanceof TileEntityChest)) return -1;
		TileEntityChest chest = (TileEntityChest) tile;
		int total = 0;
		for (int i = 0; i < chest.getSizeInventory(); i++) total += count(chest.getStackInSlot(i));
		return total;
	}

	private static int countSlot(BaseMetaTileEntity tile, int slot) {
		return count(tile.getStackInSlot(slot));
	}

	private static int countSlot(BaseMetaPipeEntity tile, int slot) {
		return count(tile.getStackInSlot(slot));
	}

	private static int count(ItemStack stack) {
		return stack == null || stack.isEmpty() ? 0 : stack.getCount();
	}

	private static void placeMachine(World world, BlockPos pos, int meta) {
		world.setBlockToAir(pos);
		ItemStack stack = new ItemStack(GregTech_API.sBlockList[1], 1, meta);
		GT_MetaMachine_Item item = (GT_MetaMachine_Item) stack.getItem();
		boolean placed = item.placeBlockAt(stack, null, world, pos, EnumFacing.UP, 0.5F, 0.5F, 0.5F, GregTech_API.sBlockList[1].getDefaultState());
		if (!placed) throw new IllegalStateException("machine " + meta + " did not place at " + pos);
	}

	private static BaseMetaTileEntity tile(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (!(tile instanceof BaseMetaTileEntity)) throw new IllegalStateException("not a GT tile at " + pos);
		return (BaseMetaTileEntity) tile;
	}

	private static BaseMetaPipeEntity tilePipe(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (!(tile instanceof BaseMetaPipeEntity)) throw new IllegalStateException("not a GT pipe at " + pos);
		return (BaseMetaPipeEntity) tile;
	}
}
