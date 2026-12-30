package gregtechmod.common.asm;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import net.minecraft.launchwrapper.IClassTransformer;

import static org.objectweb.asm.Opcodes.ALOAD;
import static org.objectweb.asm.Opcodes.ARETURN;
import static org.objectweb.asm.Opcodes.ASTORE;
import static org.objectweb.asm.Opcodes.DUP;
import static org.objectweb.asm.Opcodes.GOTO;
import static org.objectweb.asm.Opcodes.ICONST_0;
import static org.objectweb.asm.Opcodes.IFEQ;
import static org.objectweb.asm.Opcodes.IFNULL;
import static org.objectweb.asm.Opcodes.INVOKESTATIC;
import static org.objectweb.asm.Opcodes.INVOKEVIRTUAL;
import static org.objectweb.asm.Opcodes.ISTORE;
import static org.objectweb.asm.Opcodes.POP;

/**
 * JEI has no API for which category opens when an item is both a recipe input
 * and a catalyst. {@code RecipeGuiLogic.setFocus} is pointed at the machine's
 * category, and catalyst lookups list that category's recipes.
 */
public class GT_JeiRecipeFocusTransformer implements IClassTransformer {
	private static final String TARGET = "mezz.jei.gui.recipes.RecipeGuiLogic";
	private static final String PLUGIN = "mezz.jei.recipes.InternalRecipeRegistryPlugin";
	private static final String SET_FOCUS = "(Lmezz/jei/api/recipe/IFocus;)Z";
	private static final String PREFER = "(Lmezz/jei/api/recipe/IFocus;Ljava/util/List;)Ljava/util/List;";
	private static final String WANTS_ALL = "(Lmezz/jei/api/recipe/IFocus;Lmezz/jei/api/recipe/IRecipeCategory;)Z";
	private static final String WRAPPERS = "(Lmezz/jei/api/recipe/IRecipeCategory;Lmezz/jei/api/recipe/IFocus;)Ljava/util/List;";
	private static final String ALL_WRAPPERS = "(Lmezz/jei/api/recipe/IRecipeCategory;)Ljava/util/List;";
	private static final String FOCUS = "gregtechmod/integration/nei/GT_MachineRecipeFocus";

	@Override
	public byte[] transform(String name, String transformedName, byte[] basicClass) {
		if (basicClass == null) return null;
		boolean focus = TARGET.equals(name) || TARGET.equals(transformedName);
		boolean wrappers = PLUGIN.equals(name) || PLUGIN.equals(transformedName);
		if (!focus && !wrappers) return basicClass;
		try {
			ClassNode node = new ClassNode();
			ClassReader reader = new ClassReader(basicClass);
			reader.accept(node, 0);
			boolean patched = false;
			for (int i = 0; i < node.methods.size(); i++) {
				MethodNode method = node.methods.get(i);
				if (focus && "setFocus".equals(method.name) && SET_FOCUS.equals(method.desc)) {
					if (patchFocus(method)) patched = true;
				}
				if (wrappers && "getRecipeWrappers".equals(method.name) && WRAPPERS.equals(method.desc)) {
					if (patchWrappers(method)) patched = true;
				}
			}
			if (!patched) {
				GT_CoreMod.log.error("GT4 jei recipe focus: pattern not found in {}", focus ? TARGET : PLUGIN);
				return basicClass;
			}
			ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES) {
				@Override
				protected String getCommonSuperClass(String type1, String type2) {
					return common(type1, type2);
				}
			};
			node.accept(writer);
			GT_CoreMod.log.info("GT4 jei recipe focus patched {}", focus ? "RecipeGuiLogic.setFocus" : "InternalRecipeRegistryPlugin.getRecipeWrappers");
			return writer.toByteArray();
		} catch (Throwable t) {
			GT_CoreMod.log.error("GT4 jei recipe focus failed to patch RecipeGuiLogic", t);
			return basicClass;
		}
	}

	private static boolean patchFocus(MethodNode method) {
		int focusLocal = -1;
		int listLocal = -1;
		VarInsnNode storeIndex = null;
		for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
			if (!(insn instanceof MethodInsnNode)) continue;
			MethodInsnNode call = (MethodInsnNode) insn;
			if ("translateFocus".equals(call.name)) {
				AbstractInsnNode next = nextReal(call);
				if (next instanceof VarInsnNode && next.getOpcode() == ASTORE) focusLocal = ((VarInsnNode) next).var;
			}
			if ("getRecipeCategoryIndexToShowFirst".equals(call.name)) {
				AbstractInsnNode prev = prevReal(call);
				if (prev instanceof VarInsnNode && prev.getOpcode() == ALOAD) listLocal = ((VarInsnNode) prev).var;
				AbstractInsnNode next = nextReal(call);
				if (next instanceof VarInsnNode && next.getOpcode() == ISTORE) storeIndex = (VarInsnNode) next;
			}
		}
		if (focusLocal < 0 || listLocal < 0 || storeIndex == null) return false;
		LabelNode wasNull = new LabelNode();
		LabelNode end = new LabelNode();
		InsnList hook = new InsnList();
		hook.add(new VarInsnNode(ALOAD, focusLocal));
		hook.add(new VarInsnNode(ALOAD, listLocal));
		hook.add(new MethodInsnNode(INVOKESTATIC, FOCUS, "prefer", PREFER, false));
		hook.add(new InsnNode(DUP));
		hook.add(new JumpInsnNode(IFNULL, wasNull));
		hook.add(new VarInsnNode(ASTORE, listLocal));
		hook.add(new InsnNode(ICONST_0));
		hook.add(new VarInsnNode(ISTORE, storeIndex.var));
		hook.add(new JumpInsnNode(GOTO, end));
		hook.add(wasNull);
		hook.add(new InsnNode(POP));
		hook.add(end);
		method.instructions.insert(storeIndex, hook);
		return true;
	}

	private static boolean patchWrappers(MethodNode method) {
		LabelNode cont = new LabelNode();
		InsnList hook = new InsnList();
		hook.add(new VarInsnNode(ALOAD, 2));
		hook.add(new VarInsnNode(ALOAD, 1));
		hook.add(new MethodInsnNode(INVOKESTATIC, FOCUS, "wantsAll", WANTS_ALL, false));
		hook.add(new JumpInsnNode(IFEQ, cont));
		hook.add(new VarInsnNode(ALOAD, 0));
		hook.add(new VarInsnNode(ALOAD, 1));
		hook.add(new MethodInsnNode(INVOKEVIRTUAL, PLUGIN.replace('.', '/'), "getRecipeWrappers", ALL_WRAPPERS, false));
		hook.add(new InsnNode(ARETURN));
		hook.add(cont);
		method.instructions.insert(hook);
		return true;
	}

	private static AbstractInsnNode nextReal(AbstractInsnNode insn) {
		AbstractInsnNode next = insn.getNext();
		while (next instanceof LabelNode || next instanceof LineNumberNode || next instanceof FrameNode) next = next.getNext();
		return next;
	}

	private static AbstractInsnNode prevReal(AbstractInsnNode insn) {
		AbstractInsnNode prev = insn.getPrevious();
		while (prev instanceof LabelNode || prev instanceof LineNumberNode || prev instanceof FrameNode) prev = prev.getPrevious();
		return prev;
	}

	private static String common(String type1, String type2) {
		ClassLoader loader = GT_JeiRecipeFocusTransformer.class.getClassLoader();
		try {
			Class<?> a = Class.forName(type1.replace('/', '.'), false, loader);
			Class<?> b = Class.forName(type2.replace('/', '.'), false, loader);
			if (a.isAssignableFrom(b)) return type1;
			if (b.isAssignableFrom(a)) return type2;
			if (a.isInterface() || b.isInterface()) return "java/lang/Object";
			do {
				a = a.getSuperclass();
			} while (a != null && !a.isAssignableFrom(b));
			if (a == null) return "java/lang/Object";
			return a.getName().replace('.', '/');
		} catch (Throwable t) {
			return "java/lang/Object";
		}
	}
}
