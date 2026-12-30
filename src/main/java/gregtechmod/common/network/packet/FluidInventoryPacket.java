package gregtechmod.common.network.packet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

import gregtechmod.api.gui.GT_Container;
import gregtechmod.api.gui.GT_FluidSlot;

import io.netty.buffer.ByteBuf;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Container;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * @author TheDarkDnKTv
 *
 */
public class FluidInventoryPacket extends GT_Packet {
	
	private int windowId;
	private List<SlotData> slots;
	
	public FluidInventoryPacket(Map<Integer, GT_FluidSlot> slots, int windowId) {
		this();
		this.windowId = windowId;
		
		for (Entry<Integer, GT_FluidSlot> slot : slots.entrySet()) {
			this.slots.add(new SlotData(slot.getKey(), slot.getValue().getFluid()));
		}
	}
	
	public FluidInventoryPacket() {
		this.windowId = -1;
		this.slots = new ArrayList<>();
	}

	
	@Override
	public void fromBytes(ByteBuf buf) {
		super.fromBytes(buf);
		
		PacketBuffer pb = new PacketBuffer(buf);
		this.windowId = pb.readInt();
		int max = pb.readByte();
		for (int i = 0; i < max; i++) {
			slots.add(new SlotData(pb.readByte(), pb.readString(64), pb.readInt()));
		}
	}

	@Override
	public void toBytes(ByteBuf buf) {
		super.toBytes(buf);
		
		PacketBuffer pb = new PacketBuffer(buf);
		pb.writeInt(windowId);
		pb.writeByte(slots.size());
		for (SlotData slot : slots) {
			pb.writeByte(slot.slotIdx);
			pb.writeString(slot.fluidName == null ? "" : slot.fluidName);
			pb.writeInt(slot.amount);
		}
	}
	
	@Override
	public IMessage handle(MessageContext context) {
		if (context.side != Side.CLIENT)
			throw new IllegalStateException("Somehow client packet handling on server!"); 
		if (Minecraft.getMinecraft().player == null) 
			throw new IllegalStateException("Player client-side is null!"); 
		Container container = Minecraft.getMinecraft().player.openContainer;
		if (container != null && container.windowId == windowId) {
			GT_Container cont = (GT_Container) container;
			for (SlotData data : slots) {
				GT_FluidSlot slot = cont.fluidSlots.get(data.slotIdx);
				Fluid fluid = FluidRegistry.getFluid(data.fluidName);
				slot.setFluid(fluid != null ? new FluidStack(fluid, data.amount) : null);
			}
		}
		
		return null;
	}
	
	@Override
	public String toString() {
		return String.format("[id=%s, slotData=%s]", windowId, slots);
	}
	
	static class SlotData {
		
		String fluidName;
		int amount;
		int slotIdx;
		
		SlotData(int slotIdx, FluidStack fluid) {
			this(slotIdx, fluid == null || fluid.getFluid() == null ? "" : fluid.getFluid().getName(), fluid == null ? 0 : fluid.amount);
		}
		
		SlotData(int slotIdx, String fluidID, int amount) {
			this.slotIdx = slotIdx;
			this.fluidName = fluidID;
			this.amount = amount;
		}
		
		@Override
		public String toString() {
			return String.format("(fluidId=%s, amount=%d, slotIdx=%d)", fluidName, amount, slotIdx);
		}
	}
}
