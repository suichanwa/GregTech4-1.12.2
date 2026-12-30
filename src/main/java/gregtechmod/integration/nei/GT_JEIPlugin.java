package gregtechmod.integration.nei;

import java.util.ArrayList;
import java.util.List;

import gregtechmod.api.recipe.ChancedOutput;
import gregtechmod.api.recipe.Ingredient;
import gregtechmod.api.recipe.Recipe;
import gregtechmod.api.util.GT_Log;
import gregtechmod.common.gui.GT_GUIContainer_Centrifuge;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;

/**
 * The 1.7 NEI recipe handlers become JEI categories. NEI 2.4.3 has no recipe-handler API
 * and loads JEI for that job. Registration runs only when NEI itself is loaded.
 */
@JEIPlugin
public class GT_JEIPlugin implements IModPlugin {
	private static boolean active() {
		return FMLCommonHandler.instance().getSide().isClient() && Loader.isModLoaded("nei");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		if (!active()) return;
		IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
		GT_RecipeHandler[] handlers = GT_RecipeHandler.all();
		List<IRecipeCategory<GTRecipe>> categories = new ArrayList<IRecipeCategory<GTRecipe>>();
		for (int i = 0; i < handlers.length; i++) categories.add(new Category(handlers[i], gui));
		registration.addRecipeCategories(categories.toArray(new IRecipeCategory[categories.size()]));
	}

	@Override
	public void register(IModRegistry registry) {
		if (!active()) return;
		GT_RecipeHandler[] handlers = GT_RecipeHandler.all();
		int recipes = 0;
		for (int i = 0; i < handlers.length; i++) {
			GT_RecipeHandler handler = handlers[i];
			String uid = "gregtech_addon." + handler.name;
			registry.handleRecipes(Recipe.class, new WrapperFactory(), uid);
			List<Recipe> list = handler.map.getRecipes();
			registry.addRecipes(list, uid);
			recipes += list.size();
		}
		// Same transfer rectangle the 1.7 centrifuge handler registered on its GUI.
		registry.addRecipeClickArea(GT_GUIContainer_Centrifuge.class, 74, 11, 18, 12, "gregtech_addon.centrifuge");
		GT_Log.log.info("GT4 phase8 nei recipes maps={} recipes={} handler={}", Integer.valueOf(handlers.length), Integer.valueOf(recipes), handlers[0].getClass().getSimpleName());
	}

	public static final class GTRecipe implements IRecipeWrapper {
		final Recipe recipe;
		GTRecipe(Recipe recipe) { this.recipe = recipe; }

		@Override
		public void getIngredients(IIngredients ingredients) {
			List<List<ItemStack>> items = new ArrayList<List<ItemStack>>();
			for (Ingredient input : recipe.getInputs()) items.add(copies(input.getVariants(), input.getCount()));
			ingredients.setInputLists(ItemStack.class, items);
			List<List<FluidStack>> fluids = new ArrayList<List<FluidStack>>();
			for (FluidStack fluid : recipe.getFluidInputs()) {
				List<FluidStack> one = new ArrayList<FluidStack>();
				if (fluid != null) one.add(fluid.copy());
				fluids.add(one);
			}
			ingredients.setInputLists(FluidStack.class, fluids);
			ingredients.setOutputs(ItemStack.class, outputs(recipe));
			List<FluidStack> fluidOut = new ArrayList<FluidStack>();
			for (FluidStack fluid : recipe.getFluidOutputs()) if (fluid != null) fluidOut.add(fluid.copy());
			ingredients.setOutputs(FluidStack.class, fluidOut);
		}
	}

	private static final class WrapperFactory implements mezz.jei.api.recipe.IRecipeWrapperFactory<Recipe> {
		@Override
		public IRecipeWrapper getRecipeWrapper(Recipe recipe) {
			return new GTRecipe(recipe);
		}
	}

	private static final class Category implements IRecipeCategory<GTRecipe> {
		private final String uid;
		private final String title;
		private final IDrawable background;

		Category(GT_RecipeHandler handler, IGuiHelper gui) {
			this.uid = "gregtech_addon." + handler.name;
			this.title = I18n.format(handler.langKey);
			this.background = gui.createBlankDrawable(166, 80);
		}

		@Override public String getUid() { return uid; }
		@Override public String getTitle() { return title; }
		@Override public String getModName() { return "GregTech"; }
		@Override public IDrawable getBackground() { return background; }

		@Override
		public void setRecipe(IRecipeLayout layout, GTRecipe wrapper, IIngredients ingredients) {
			Recipe recipe = wrapper.recipe;
			int slot = 0;
			List<Ingredient> inputs = recipe.getInputs();
			for (int i = 0; i < inputs.size(); i++) {
				layout.getItemStacks().init(slot, true, 4 + i * 18, 4);
				layout.getItemStacks().set(slot, copies(inputs.get(i).getVariants(), inputs.get(i).getCount()));
				slot++;
			}
			List<ItemStack> outs = outputs(recipe);
			for (int i = 0; i < outs.size(); i++) {
				layout.getItemStacks().init(slot, false, 90 + (i % 4) * 18, 4 + (i / 4) * 18);
				layout.getItemStacks().set(slot, outs.get(i));
				slot++;
			}
			List<FluidStack> fluidIn = recipe.getFluidInputs();
			for (int i = 0; i < fluidIn.size(); i++) {
				if (fluidIn.get(i) == null) continue;
				layout.getFluidStacks().init(slot, true, 4 + i * 18, 28);
				layout.getFluidStacks().set(slot, fluidIn.get(i).copy());
				slot++;
			}
		}
	}

	private static List<ItemStack> copies(List<ItemStack> stacks, int count) {
		List<ItemStack> out = new ArrayList<ItemStack>();
		if (stacks == null) return out;
		for (int i = 0; i < stacks.size(); i++) {
			ItemStack stack = stacks.get(i);
			if (stack == null || stack.isEmpty()) continue;
			ItemStack copy = stack.copy();
			if (count > 0) copy.setCount(count);
			out.add(copy);
		}
		return out;
	}

	private static List<ItemStack> outputs(Recipe recipe) {
		List<ItemStack> out = new ArrayList<ItemStack>();
		List<ItemStack> direct = recipe.getOutputs();
		for (int i = 0; i < direct.size(); i++) {
			ItemStack stack = direct.get(i);
			if (stack != null && !stack.isEmpty()) out.add(stack.copy());
		}
		List<ChancedOutput> chanced = recipe.getChancedOutputs();
		for (int i = 0; i < chanced.size(); i++) {
			ItemStack stack = chanced.get(i).getStack();
			if (stack != null && !stack.isEmpty()) out.add(stack.copy());
		}
		return out;
	}
}
