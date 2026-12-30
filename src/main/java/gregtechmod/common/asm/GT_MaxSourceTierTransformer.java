package gregtechmod.common.asm;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import net.minecraft.launchwrapper.IClassTransformer;

import static org.objectweb.asm.Opcodes.ALOAD;
import static org.objectweb.asm.Opcodes.DLOAD;
import static org.objectweb.asm.Opcodes.GETSTATIC;
import static org.objectweb.asm.Opcodes.INVOKESTATIC;

/**
 * IC2 2.8's live energy path is {@code EnergyCalculatorLeg.emit}. It calls
 * {@code injectEnergy(direction, amountAfterLoss, getTierFromPower(amountAfterLoss))}.
 * That third value is not the source's max tier. This replaces the
 * {@code getTierFromPower} call with {@link GT_MaxSourceTier#fromPath(Object)}.
 */
public class GT_MaxSourceTierTransformer implements IClassTransformer {
	private static final String TARGET = "ic2.core.energy.leg.EnergyCalculatorLeg";
	private static final String EMIT = "(Lic2/core/energy/leg/EnergyPath;DLic2/core/energy/leg/EnergyCalculatorLeg$GridData;I)D";

	@Override
	public byte[] transform(String name, String transformedName, byte[] basicClass) {
		if (basicClass == null) return null;
		if (!TARGET.equals(name) && !TARGET.equals(transformedName)) return basicClass;
		try {
			ClassNode node = new ClassNode();
			new ClassReader(basicClass).accept(node, 0);
			int patched = 0;
			for (MethodNode method : node.methods) {
				if (!"emit".equals(method.name) || !EMIT.equals(method.desc)) continue;
				for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
					if (!(insn instanceof MethodInsnNode)) continue;
					MethodInsnNode tier = (MethodInsnNode) insn;
					if (!"getTierFromPower".equals(tier.name)) continue;
					AbstractInsnNode inject = nextReal(insn);
					if (inject != null && inject.getOpcode() == org.objectweb.asm.Opcodes.I2D) inject = nextReal(inject);
					if (!(inject instanceof MethodInsnNode) || !"injectEnergy".equals(((MethodInsnNode) inject).name)) continue;
					AbstractInsnNode dload = prevReal(insn);
					AbstractInsnNode getstatic = dload == null ? null : prevReal(dload);
					if (dload == null || dload.getOpcode() != DLOAD) continue;
					if (getstatic == null || getstatic.getOpcode() != GETSTATIC) continue;
					InsnList replacement = new InsnList();
					replacement.add(new VarInsnNode(ALOAD, 0));
					replacement.add(new MethodInsnNode(INVOKESTATIC, "gregtechmod/common/asm/GT_MaxSourceTier", "fromPath", "(Ljava/lang/Object;)I", false));
					method.instructions.insert(getstatic, replacement);
					method.instructions.remove(getstatic);
					method.instructions.remove(dload);
					method.instructions.remove(tier);
					patched++;
				}
			}
			if (patched != 1) {
				GT_CoreMod.log.error("GT4 phase7 energy transformer patched {} emit sites, expected 1", Integer.valueOf(patched));
				return basicClass;
			}
			ClassWriter writer = new ClassWriter(0);
			node.accept(writer);
			GT_CoreMod.log.info("GT4 phase7 energy transformer patched EnergyCalculatorLeg.emit");
			return writer.toByteArray();
		} catch (Throwable t) {
			GT_CoreMod.log.error("GT4 phase7 energy transformer failed", t);
			return basicClass;
		}
	}

	private static AbstractInsnNode nextReal(AbstractInsnNode node) {
		node = node.getNext();
		while (node != null && node.getOpcode() < 0) node = node.getNext();
		return node;
	}

	private static AbstractInsnNode prevReal(AbstractInsnNode node) {
		node = node.getPrevious();
		while (node != null && node.getOpcode() < 0) node = node.getPrevious();
		return node;
	}
}
