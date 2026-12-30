package gregtechmod.integration.nei;

import gregtechmod.api.recipe.RecipeMap;
import gregtechmod.integration.nei.handlers.AlloySmelterRecipeHandler;
import gregtechmod.integration.nei.handlers.AssemblerRecipeHandler;
import gregtechmod.integration.nei.handlers.BenderRecipeHandler;
import gregtechmod.integration.nei.handlers.BlastRecipeHandler;
import gregtechmod.integration.nei.handlers.BronzeBlastRecipeHandler;
import gregtechmod.integration.nei.handlers.CannerRecipeHandler;
import gregtechmod.integration.nei.handlers.CentrifugeRecipeHandler;
import gregtechmod.integration.nei.handlers.ChemicalRecipeHandler;
import gregtechmod.integration.nei.handlers.CutterRecipeHandler;
import gregtechmod.integration.nei.handlers.DieselGeneratorRecipeHandler;
import gregtechmod.integration.nei.handlers.DistillationRecipeHandler;
import gregtechmod.integration.nei.handlers.ElectrolyzerRecipeHandler;
import gregtechmod.integration.nei.handlers.ExtruderRecipeHandler;
import gregtechmod.integration.nei.handlers.FusionRecipeHandler;
import gregtechmod.integration.nei.handlers.GasTurbineRecipeHandler;
import gregtechmod.integration.nei.handlers.GrinderRecipeHandler;
import gregtechmod.integration.nei.handlers.HammerRecipeHandler;
import gregtechmod.integration.nei.handlers.ImplosionRecipeHandler;
import gregtechmod.integration.nei.handlers.LatheRecipeHandler;
import gregtechmod.integration.nei.handlers.MagicGeneratorRecipeHandler;
import gregtechmod.integration.nei.handlers.PlasmaGeneratorRecipeHandler;
import gregtechmod.integration.nei.handlers.SawmillRecipeHandler;
import gregtechmod.integration.nei.handlers.SemifluidGeneratorRecipeHandler;
import gregtechmod.integration.nei.handlers.ThermalGeneratorRecipeHandler;
import gregtechmod.integration.nei.handlers.VacuumFreezerRecipeHandler;
import gregtechmod.integration.nei.handlers.WiremillRecipeHandler;

/**
 * One 1.7 NEI recipe page. NEI 2.4.3 has no {@code TemplateRecipeHandler},
 * so each page is a JEI category with the same recipe id and recipe map.
 */
public abstract class GT_RecipeHandler {
	public final String name;
	public final String recipeId;
	public final String langKey;
	public final RecipeMap<?> map;

	protected GT_RecipeHandler(String name, String recipeId, String langKey, RecipeMap<?> map) {
		this.name = name;
		this.recipeId = recipeId;
		this.langKey = langKey;
		this.map = map;
	}

	public static GT_RecipeHandler[] all() {
		return new GT_RecipeHandler[] {
				new CentrifugeRecipeHandler(),
				new ElectrolyzerRecipeHandler(),
				new ChemicalRecipeHandler(),
				new VacuumFreezerRecipeHandler(),
				new GrinderRecipeHandler(),
				new BlastRecipeHandler(),
				new BronzeBlastRecipeHandler(),
				new SawmillRecipeHandler(),
				new ImplosionRecipeHandler(),
				new FusionRecipeHandler(),
				new DistillationRecipeHandler(),
				new WiremillRecipeHandler(),
				new AlloySmelterRecipeHandler(),
				new HammerRecipeHandler(),
				new CannerRecipeHandler(),
				new BenderRecipeHandler(),
				new AssemblerRecipeHandler(),
				new LatheRecipeHandler(),
				new CutterRecipeHandler(),
				new ExtruderRecipeHandler(),
				new ThermalGeneratorRecipeHandler(),
				new DieselGeneratorRecipeHandler(),
				new GasTurbineRecipeHandler(),
				new SemifluidGeneratorRecipeHandler(),
				new PlasmaGeneratorRecipeHandler(),
				new MagicGeneratorRecipeHandler()
		};
	}
}
