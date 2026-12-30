package gregtechmod.common.asm;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import net.minecraft.launchwrapper.IClassTransformer;

/**
 * NEI 2.4.3 calls {@code JeiRuntime.getActiveAdvancedGuiHandlers(GuiContainer)}.
 * JEI 4.16.1 no longer has that method, so opening an inventory logs
 * {@code NoSuchMethodError}. This adds the method and forwards it to
 * {@code GT_JeiRuntimeCompat}. It does not patch IC2 or Minecraft.
 */
public class GT_JeiAdvancedHandlerTransformer implements IClassTransformer {
	private static final String TARGET = "mezz.jei.runtime.JeiRuntime";
	private static final String DESC = "(Lnet/minecraft/client/gui/inventory/GuiContainer;)Ljava/util/List;";

	@Override
	public byte[] transform(String name, String transformedName, byte[] basicClass) {
		if (basicClass == null) return null;
		if (!TARGET.equals(name) && !TARGET.equals(transformedName)) return basicClass;
		try {
			ClassNode node = new ClassNode();
			new ClassReader(basicClass).accept(node, 0);
			for (int i = 0; i < node.methods.size(); i++) {
				if ("getActiveAdvancedGuiHandlers".equals(node.methods.get(i).name)) return basicClass;
			}
			MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, "getActiveAdvancedGuiHandlers", DESC, null, null);
			InsnList insns = method.instructions;
			insns.add(new VarInsnNode(Opcodes.ALOAD, 1));
			insns.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
					"gregtechmod/integration/nei/GT_JeiRuntimeCompat",
					"active",
					DESC,
					false));
			insns.add(new InsnNode(Opcodes.ARETURN));
			method.maxStack = 1;
			method.maxLocals = 2;
			node.methods.add(method);
			ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
			node.accept(writer);
			GT_CoreMod.log.info("GT4 phase8 nei added JeiRuntime.getActiveAdvancedGuiHandlers");
			return writer.toByteArray();
		} catch (Throwable t) {
			GT_CoreMod.log.error("GT4 phase8 nei failed to patch JeiRuntime", t);
			return basicClass;
		}
	}
}
