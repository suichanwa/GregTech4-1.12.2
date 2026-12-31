package gregtechmod.integration.nei;

import gregtechmod.api.recipe.RecipeMap;
import gregtechmod.common.recipe.RecipeMaps;

/**
 * One 1.7 NEI recipe page. NEI 2.4.3 has no {@code TemplateRecipeHandler},
 * so each page is a JEI category with the same recipe id and recipe map.
 */
public final class GT_RecipeHandler {
	public final String name;
	public final String recipeId;
	public final String langKey;
	public final RecipeMap<?> map;

	private GT_RecipeHandler(String name, String recipeId, String langKey, RecipeMap<?> map) {
		this.name = name;
		this.recipeId = recipeId;
		this.langKey = langKey;
		this.map = map;
	}

	private static GT_RecipeHandler of(String name, String recipeId, String langKey, RecipeMap<?> map) {
		return new GT_RecipeHandler(name, recipeId, langKey, map);
	}

	public static GT_RecipeHandler[] all() {
		return new GT_RecipeHandler[] {
				of("centrifuge",          "gregtech.Centrifuge",          "nei.centrifuge.title",            RecipeMaps.CENTRIFUGE),
				of("electrolyzer",        "gregtech.Electrolyzer",        "nei.electrolyzer.title",          RecipeMaps.ELECTROLYZER),
				of("chemical",            "gregtech.Chemicalreactor",     "nei.chemical_reactor.title",      RecipeMaps.CHEMICAL),
				of("vacuum_freezer",      "gregtech.VacuumFreezer",       "nei.vacuum_freezer.title",        RecipeMaps.VACUUM_FREEZER),
				of("grinder",             "gregtech.Grinder",             "nei.grinder.title",               RecipeMaps.GRINDER),
				of("blast",               "gregtech.Blast",               "nei.blast_furnance.title",        RecipeMaps.BLAST_FURNACE),
				of("bronze_blast",        "gregtech.BronzeBlast",         "nei.bronze_blast_furnance.title", RecipeMaps.BRONZE_BLAST_FURNACE),
				of("sawmill",             "gregtech.Sawmill",             "nei.sawmill.title",               RecipeMaps.SAWMILL),
				of("implosion",           "gregtech.Implosion",           "nei.implosion_compressor.title",  RecipeMaps.IMPLOSION_COMPRESSOR),
				of("fusion",              "gregtech.Fusionreactor",       "nei.fusion_reactor.title",        RecipeMaps.FUSION_REACTOR),
				of("distillation",        "gregtech.Distillation",        "nei.distillation_tower.title",    RecipeMaps.DISTILLATION),
				of("wiremill",            "gregtech.Wiremill",            "nei.wiremill.title",              RecipeMaps.WIREMILL),
				of("alloy",               "gregtech.Alloy",               "nei.alloy_smelter.title",         RecipeMaps.ALLOY_SMELTING),
				of("hammer",              "gregtech.Hammer",              "nei.hammer.title",                RecipeMaps.HAMMER),
				of("canner",              "gregtech.Canner",              "nei.canner.title",                RecipeMaps.CANNING),
				of("bender",              "gregtech.Bender",              "nei.bender.title",                RecipeMaps.BENDING),
				of("assembler",           "gregtech.Assembler",           "nei.assembler.title",             RecipeMaps.ASSEMBLING),
				of("lathe",               "gregtech.Lathe",               "nei.lathe.title",                 RecipeMaps.LATHE),
				of("cutter",              "gregtech.Cutter",              "nei.cutter.title",                RecipeMaps.CUTTING),
				of("extruder",            "gregtech.Extruder",            "nei.extruder.title",              RecipeMaps.EXTRUDING),
				of("thermal_generator",   "gregtech.thermal_generator",   "nei.thermal_generator.title",     RecipeMaps.HOT_FUELS),
				of("diesel_generator",    "gregtech.diesel_generator",    "nei.diesel_generator.title",      RecipeMaps.DIESEL_FUELS),
				of("gas_turbine",         "gregtech.gas_turbine",         "nei.gas_turbine.title",           RecipeMaps.TURBINE_FUELS),
				of("semifluid_generator", "gregtech.semifluid_generator", "nei.semifluid_generator.title",   RecipeMaps.DENSE_FUELS),
				of("plasma_generator",    "gregtech.plasma_generator",    "nei.plasma_generator.title",      RecipeMaps.PLASMA_FUELS),
				of("magic_generator",     "gregtech.magic_generator",     "nei.magic_generator.title",       RecipeMaps.MAGIC_FUELS)
		};
	}
}
