package gregtechmod.api.metatileentity;

import gregtechmod.api.interfaces.IIC2TileEntity;
import ic2.api.energy.EnergyNet;
import ic2.api.energy.tile.IEnergyAcceptor;
import ic2.api.energy.tile.IEnergyEmitter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.EnumFacing;

/**
 * NEVER INCLUDE THIS FILE IN YOUR MOD!!!
 *
 * This file contains all the needed 'implements' of the Interfaces for the Industrial Craft Stuff.
 * The direction is the flow from the emitter toward this tile, so the receiving face is the opposite.
 * The third argument is a tier index. {@code GT_MaxSourceTierTransformer} makes it the grid's max
 * source tier. Without that patch IC2 passes {@code getTierFromPower(amount)} after cable loss.
 * {@code getPowerFromTier} turns the tier index back into an EU packet size.
 */
public class BaseMetaTileEntityIC extends BaseMetaTileEntity implements IIC2TileEntity {
	public static final class Phase7Inject {
		public final double amount;
		public final double voltage;
		public final int tierArg;
		public final int tierFromAmount;

		public Phase7Inject(double amount, double voltage, int tierArg, int tierFromAmount) {
			this.amount = amount;
			this.voltage = voltage;
			this.tierArg = tierArg;
			this.tierFromAmount = tierFromAmount;
		}
	}

	public static final List<Phase7Inject> PHASE7_INJECTS = Collections.synchronizedList(new ArrayList<Phase7Inject>());
	private static final boolean PHASE7 = "true".equalsIgnoreCase(System.getenv("GT4_PHASE7_PROOF"));

	public BaseMetaTileEntityIC() {
		super();
	}

	@Override
	public double injectEnergy(EnumFacing direction, double amount, double voltage) {
		if (direction == null || amount <= 0) return amount;
		if (PHASE7 && PHASE7_INJECTS.size() < 80) {
			int tierArg = (int) voltage;
			int fromAmount = EnergyNet.instance.getTierFromPower(amount);
			PHASE7_INJECTS.add(new Phase7Inject(amount, voltage, tierArg, fromAmount));
			if (PHASE7_INJECTS.size() <= 12) {
				gregtechmod.GT_Mod.logger.info("GT4 phase7 inject amount={} voltage={} tierArg={} tierFromAmount={}",
						Double.valueOf(amount), Double.valueOf(voltage), Integer.valueOf(tierArg), Integer.valueOf(fromAmount));
			}
		}
		EnumFacing face = direction.getOpposite();
		long packetVoltage = (long) EnergyNet.instance.getPowerFromTier((int) voltage);
		if (packetVoltage <= 0) return amount;
		double amps = amount / (double) packetVoltage;
		return injectEnergyUnits((byte) face.ordinal(), (int) packetVoltage, amps) ? 0 : amount;
	}

	@Override
	public boolean isTeleporterCompatible(EnumFacing side) {
		return side != null && hasValidMetaTileEntity() && mMetaTileEntity.isTeleporterCompatible();
	}

	@Override
	public boolean acceptsEnergyFrom(IEnergyEmitter emitter, EnumFacing direction) {
		return direction != null && inputEnergyFrom((byte) direction.ordinal());
	}

	@Override
	public boolean emitsEnergyTo(IEnergyAcceptor receiver, EnumFacing direction) {
		return direction != null && outputsEnergyTo((byte) direction.ordinal());
	}
}
