package gregtechmod.common.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Balanced defaults and config overrides for GregTech 4 tool stats.
 * Stored in config/GregTech/ToolBalance.cfg.
 */
public final class GT_ToolBalanceConfig {
	// Material tool tiers (compared to vanilla Iron: 250/6.0/2.0/2, Diamond: 1561/8.0/3.0/3)
	public static int flintDurability = 131, flintHarvestLevel = 1, flintEnchantability = 6;
	public static float flintEfficiency = 4.5F, flintDamage = 1.5F;

	public static int steelDurability = 750, steelHarvestLevel = 2, steelEnchantability = 12;
	public static float steelEfficiency = 7.0F, steelDamage = 2.5F;

	public static int tungstenSteelDurability = 2400, tungstenSteelHarvestLevel = 4, tungstenSteelEnchantability = 10;
	public static float tungstenSteelEfficiency = 10.0F, tungstenSteelDamage = 3.5F;

	// Utility tools
	public static int crowbarDurability = 256, crowbarDamage = 2;
	public static int screwdriverIronDurability = 256, screwdriverIronDamage = 1;
	public static int screwdriverTungstenSteelDurability = 2400, screwdriverTungstenSteelDamage = 2;

	public static int wrenchIronDurability = 128, wrenchIronDamage = 0;
	public static int wrenchBronzeDurability = 256, wrenchBronzeDamage = 0;
	public static int wrenchSteelDurability = 750, wrenchSteelDamage = 0;
	public static int wrenchTungstenSteelDurability = 2400, wrenchTungstenSteelDamage = 0;

	public static int hammerRubberDurability = 128, hammerRubberDamage = 1;
	public static int hammerPlasticDurability = 750, hammerPlasticDamage = 1;
	public static int hammerIronDurability = 128, hammerIronDamage = 2;
	public static int hammerBronzeDurability = 256, hammerBronzeDamage = 3;
	public static int hammerSteelDurability = 750, hammerSteelDamage = 4;
	public static int hammerTungstenSteelDurability = 2400, hammerTungstenSteelDamage = 5;
	public static int hammerDiamondDurability = 1561, hammerDiamondDamage = 4;

	public static int fileIronDurability = 128, fileIronDamage = 1;
	public static int fileBronzeDurability = 256, fileBronzeDamage = 1;
	public static int fileSteelDurability = 750, fileSteelDamage = 2;
	public static int fileTungstenSteelDurability = 2400, fileTungstenSteelDamage = 2;

	public static int sawIronDurability = 128, sawIronDamage = 2, sawIronHarvest = 2;
	public static float sawIronEfficiency = 3.0F;
	public static int sawBronzeDurability = 256, sawBronzeDamage = 3, sawBronzeHarvest = 2;
	public static float sawBronzeEfficiency = 4.0F;
	public static int sawSteelDurability = 750, sawSteelDamage = 4, sawSteelHarvest = 3;
	public static float sawSteelEfficiency = 6.0F;
	public static int sawTungstenSteelDurability = 2400, sawTungstenSteelDamage = 5, sawTungstenSteelHarvest = 4;
	public static float sawTungstenSteelEfficiency = 8.0F;

	// Electric tools
	public static int electricSawDamage = 5, electricSawHarvest = 3;
	public static float electricSawEfficiency = 8.0F;
	public static int advancedSawDamage = 7, advancedSawHarvest = 4;
	public static float advancedSawEfficiency = 10.0F;

	public static int steelJackhammerDamage = 0, steelJackhammerHarvest = 2;
	public static float steelJackhammerEfficiency = 12.0F;
	public static int diamondJackhammerDamage = 0, diamondJackhammerHarvest = 3;
	public static float diamondJackhammerEfficiency = 24.0F;

	public static int rockcutterDamage = 0, rockcutterHarvest = 4;
	public static float rockcutterEfficiency = 3.0F;

	public static int advancedDrillDamage = 4, advancedDrillHarvest = 4;
	public static float advancedDrillEfficiency = 18.0F;

	public static int scoopAluminiumDurability = 200, scoopAluminiumDamage = 0, scoopAluminiumHarvest = 2;
	public static float scoopAluminiumEfficiency = 6.0F;

	private GT_ToolBalanceConfig() {}

	public static void load(File configDir) {
		Configuration cfg = new Configuration(new File(configDir, "ToolBalance.cfg"));
		cfg.load();
		cfg.setCategoryComment("tiers", "Material tool tier stats (compared to vanilla Iron: 250/6.0/2.0/2, Diamond: 1561/8.0/3.0/3).");
		cfg.setCategoryComment("utility", "Durability and attack damage for GT4 utility tools. 0 damage adds no bonus weapon damage.");
		cfg.setCategoryComment("saws", "Durability, attack damage, harvest level, and mining speed for GT4 saws.");
		cfg.setCategoryComment("electric", "Attack damage, harvest level, and mining speed for GT4 electric tools.");

		// Material tiers
		flintDurability = cfg.get("tiers", "flint.durability", flintDurability).getInt(flintDurability);
		flintHarvestLevel = cfg.get("tiers", "flint.harvest_level", flintHarvestLevel).getInt(flintHarvestLevel);
		flintEnchantability = cfg.get("tiers", "flint.enchantability", flintEnchantability).getInt(flintEnchantability);
		flintEfficiency = cfg.getFloat("flint.efficiency", "tiers", flintEfficiency, 0.5F, 100.0F, "Mining speed");
		flintDamage = cfg.getFloat("flint.damage", "tiers", flintDamage, 0.0F, 100.0F, "Base bonus attack damage (swords add +3.0)");

		steelDurability = cfg.get("tiers", "steel.durability", steelDurability).getInt(steelDurability);
		steelHarvestLevel = cfg.get("tiers", "steel.harvest_level", steelHarvestLevel).getInt(steelHarvestLevel);
		steelEnchantability = cfg.get("tiers", "steel.enchantability", steelEnchantability).getInt(steelEnchantability);
		steelEfficiency = cfg.getFloat("steel.efficiency", "tiers", steelEfficiency, 0.5F, 100.0F, "Mining speed");
		steelDamage = cfg.getFloat("steel.damage", "tiers", steelDamage, 0.0F, 100.0F, "Base bonus attack damage (swords add +3.0)");

		tungstenSteelDurability = cfg.get("tiers", "tungstensteel.durability", tungstenSteelDurability).getInt(tungstenSteelDurability);
		tungstenSteelHarvestLevel = cfg.get("tiers", "tungstensteel.harvest_level", tungstenSteelHarvestLevel).getInt(tungstenSteelHarvestLevel);
		tungstenSteelEnchantability = cfg.get("tiers", "tungstensteel.enchantability", tungstenSteelEnchantability).getInt(tungstenSteelEnchantability);
		tungstenSteelEfficiency = cfg.getFloat("tungstensteel.efficiency", "tiers", tungstenSteelEfficiency, 0.5F, 100.0F, "Mining speed");
		tungstenSteelDamage = cfg.getFloat("tungstensteel.damage", "tiers", tungstenSteelDamage, 0.0F, 100.0F, "Base bonus attack damage (swords add +3.0)");

		// Utility tools
		crowbarDurability = cfg.get("utility", "crowbar.durability", crowbarDurability).getInt(crowbarDurability);
		crowbarDamage = cfg.get("utility", "crowbar.damage", crowbarDamage).getInt(crowbarDamage);
		screwdriverIronDurability = cfg.get("utility", "screwdriver_iron.durability", screwdriverIronDurability).getInt(screwdriverIronDurability);
		screwdriverIronDamage = cfg.get("utility", "screwdriver_iron.damage", screwdriverIronDamage).getInt(screwdriverIronDamage);
		screwdriverTungstenSteelDurability = cfg.get("utility", "screwdriver_tungstensteel.durability", screwdriverTungstenSteelDurability).getInt(screwdriverTungstenSteelDurability);
		screwdriverTungstenSteelDamage = cfg.get("utility", "screwdriver_tungstensteel.damage", screwdriverTungstenSteelDamage).getInt(screwdriverTungstenSteelDamage);

		wrenchIronDurability = cfg.get("utility", "wrench_iron.durability", wrenchIronDurability).getInt(wrenchIronDurability);
		wrenchIronDamage = cfg.get("utility", "wrench_iron.damage", wrenchIronDamage).getInt(wrenchIronDamage);
		wrenchBronzeDurability = cfg.get("utility", "wrench_bronze.durability", wrenchBronzeDurability).getInt(wrenchBronzeDurability);
		wrenchBronzeDamage = cfg.get("utility", "wrench_bronze.damage", wrenchBronzeDamage).getInt(wrenchBronzeDamage);
		wrenchSteelDurability = cfg.get("utility", "wrench_steel.durability", wrenchSteelDurability).getInt(wrenchSteelDurability);
		wrenchSteelDamage = cfg.get("utility", "wrench_steel.damage", wrenchSteelDamage).getInt(wrenchSteelDamage);
		wrenchTungstenSteelDurability = cfg.get("utility", "wrench_tungstensteel.durability", wrenchTungstenSteelDurability).getInt(wrenchTungstenSteelDurability);
		wrenchTungstenSteelDamage = cfg.get("utility", "wrench_tungstensteel.damage", wrenchTungstenSteelDamage).getInt(wrenchTungstenSteelDamage);

		hammerRubberDurability = cfg.get("utility", "hammer_rubber.durability", hammerRubberDurability).getInt(hammerRubberDurability);
		hammerRubberDamage = cfg.get("utility", "hammer_rubber.damage", hammerRubberDamage).getInt(hammerRubberDamage);
		hammerPlasticDurability = cfg.get("utility", "hammer_plastic.durability", hammerPlasticDurability).getInt(hammerPlasticDurability);
		hammerPlasticDamage = cfg.get("utility", "hammer_plastic.damage", hammerPlasticDamage).getInt(hammerPlasticDamage);
		hammerIronDurability = cfg.get("utility", "hammer_iron.durability", hammerIronDurability).getInt(hammerIronDurability);
		hammerIronDamage = cfg.get("utility", "hammer_iron.damage", hammerIronDamage).getInt(hammerIronDamage);
		hammerBronzeDurability = cfg.get("utility", "hammer_bronze.durability", hammerBronzeDurability).getInt(hammerBronzeDurability);
		hammerBronzeDamage = cfg.get("utility", "hammer_bronze.damage", hammerBronzeDamage).getInt(hammerBronzeDamage);
		hammerSteelDurability = cfg.get("utility", "hammer_steel.durability", hammerSteelDurability).getInt(hammerSteelDurability);
		hammerSteelDamage = cfg.get("utility", "hammer_steel.damage", hammerSteelDamage).getInt(hammerSteelDamage);
		hammerTungstenSteelDurability = cfg.get("utility", "hammer_tungstensteel.durability", hammerTungstenSteelDurability).getInt(hammerTungstenSteelDurability);
		hammerTungstenSteelDamage = cfg.get("utility", "hammer_tungstensteel.damage", hammerTungstenSteelDamage).getInt(hammerTungstenSteelDamage);
		hammerDiamondDurability = cfg.get("utility", "hammer_diamond.durability", hammerDiamondDurability).getInt(hammerDiamondDurability);
		hammerDiamondDamage = cfg.get("utility", "hammer_diamond.damage", hammerDiamondDamage).getInt(hammerDiamondDamage);

		fileIronDurability = cfg.get("utility", "file_iron.durability", fileIronDurability).getInt(fileIronDurability);
		fileIronDamage = cfg.get("utility", "file_iron.damage", fileIronDamage).getInt(fileIronDamage);
		fileBronzeDurability = cfg.get("utility", "file_bronze.durability", fileBronzeDurability).getInt(fileBronzeDurability);
		fileBronzeDamage = cfg.get("utility", "file_bronze.damage", fileBronzeDamage).getInt(fileBronzeDamage);
		fileSteelDurability = cfg.get("utility", "file_steel.durability", fileSteelDurability).getInt(fileSteelDurability);
		fileSteelDamage = cfg.get("utility", "file_steel.damage", fileSteelDamage).getInt(fileSteelDamage);
		fileTungstenSteelDurability = cfg.get("utility", "file_tungstensteel.durability", fileTungstenSteelDurability).getInt(fileTungstenSteelDurability);
		fileTungstenSteelDamage = cfg.get("utility", "file_tungstensteel.damage", fileTungstenSteelDamage).getInt(fileTungstenSteelDamage);

		scoopAluminiumDurability = cfg.get("utility", "scoop_aluminium.durability", scoopAluminiumDurability).getInt(scoopAluminiumDurability);
		scoopAluminiumDamage = cfg.get("utility", "scoop_aluminium.damage", scoopAluminiumDamage).getInt(scoopAluminiumDamage);
		scoopAluminiumHarvest = cfg.get("utility", "scoop_aluminium.harvest_level", scoopAluminiumHarvest).getInt(scoopAluminiumHarvest);
		scoopAluminiumEfficiency = cfg.getFloat("scoop_aluminium.efficiency", "utility", scoopAluminiumEfficiency, 0.5F, 100.0F, "Mining speed");

		// Saws
		sawIronDurability = cfg.get("saws", "iron.durability", sawIronDurability).getInt(sawIronDurability);
		sawIronDamage = cfg.get("saws", "iron.damage", sawIronDamage).getInt(sawIronDamage);
		sawIronHarvest = cfg.get("saws", "iron.harvest_level", sawIronHarvest).getInt(sawIronHarvest);
		sawIronEfficiency = cfg.getFloat("iron.efficiency", "saws", sawIronEfficiency, 0.5F, 100.0F, "Mining speed");

		sawBronzeDurability = cfg.get("saws", "bronze.durability", sawBronzeDurability).getInt(sawBronzeDurability);
		sawBronzeDamage = cfg.get("saws", "bronze.damage", sawBronzeDamage).getInt(sawBronzeDamage);
		sawBronzeHarvest = cfg.get("saws", "bronze.harvest_level", sawBronzeHarvest).getInt(sawBronzeHarvest);
		sawBronzeEfficiency = cfg.getFloat("bronze.efficiency", "saws", sawBronzeEfficiency, 0.5F, 100.0F, "Mining speed");

		sawSteelDurability = cfg.get("saws", "steel.durability", sawSteelDurability).getInt(sawSteelDurability);
		sawSteelDamage = cfg.get("saws", "steel.damage", sawSteelDamage).getInt(sawSteelDamage);
		sawSteelHarvest = cfg.get("saws", "steel.harvest_level", sawSteelHarvest).getInt(sawSteelHarvest);
		sawSteelEfficiency = cfg.getFloat("steel.efficiency", "saws", sawSteelEfficiency, 0.5F, 100.0F, "Mining speed");

		sawTungstenSteelDurability = cfg.get("saws", "tungstensteel.durability", sawTungstenSteelDurability).getInt(sawTungstenSteelDurability);
		sawTungstenSteelDamage = cfg.get("saws", "tungstensteel.damage", sawTungstenSteelDamage).getInt(sawTungstenSteelDamage);
		sawTungstenSteelHarvest = cfg.get("saws", "tungstensteel.harvest_level", sawTungstenSteelHarvest).getInt(sawTungstenSteelHarvest);
		sawTungstenSteelEfficiency = cfg.getFloat("tungstensteel.efficiency", "saws", sawTungstenSteelEfficiency, 0.5F, 100.0F, "Mining speed");

		// Electric tools
		electricSawDamage = cfg.get("electric", "electric_saw.damage", electricSawDamage).getInt(electricSawDamage);
		electricSawHarvest = cfg.get("electric", "electric_saw.harvest_level", electricSawHarvest).getInt(electricSawHarvest);
		electricSawEfficiency = cfg.getFloat("electric_saw.efficiency", "electric", electricSawEfficiency, 0.5F, 100.0F, "Mining speed");

		advancedSawDamage = cfg.get("electric", "advanced_saw.damage", advancedSawDamage).getInt(advancedSawDamage);
		advancedSawHarvest = cfg.get("electric", "advanced_saw.harvest_level", advancedSawHarvest).getInt(advancedSawHarvest);
		advancedSawEfficiency = cfg.getFloat("advanced_saw.efficiency", "electric", advancedSawEfficiency, 0.5F, 100.0F, "Mining speed");

		steelJackhammerDamage = cfg.get("electric", "steel_jackhammer.damage", steelJackhammerDamage).getInt(steelJackhammerDamage);
		steelJackhammerHarvest = cfg.get("electric", "steel_jackhammer.harvest_level", steelJackhammerHarvest).getInt(steelJackhammerHarvest);
		steelJackhammerEfficiency = cfg.getFloat("steel_jackhammer.efficiency", "electric", steelJackhammerEfficiency, 0.5F, 100.0F, "Mining speed");

		diamondJackhammerDamage = cfg.get("electric", "diamond_jackhammer.damage", diamondJackhammerDamage).getInt(diamondJackhammerDamage);
		diamondJackhammerHarvest = cfg.get("electric", "diamond_jackhammer.harvest_level", diamondJackhammerHarvest).getInt(diamondJackhammerHarvest);
		diamondJackhammerEfficiency = cfg.getFloat("diamond_jackhammer.efficiency", "electric", diamondJackhammerEfficiency, 0.5F, 100.0F, "Mining speed");

		rockcutterDamage = cfg.get("electric", "rockcutter.damage", rockcutterDamage).getInt(rockcutterDamage);
		rockcutterHarvest = cfg.get("electric", "rockcutter.harvest_level", rockcutterHarvest).getInt(rockcutterHarvest);
		rockcutterEfficiency = cfg.getFloat("rockcutter.efficiency", "electric", rockcutterEfficiency, 0.5F, 100.0F, "Mining speed");

		advancedDrillDamage = cfg.get("electric", "advanced_drill.damage", advancedDrillDamage).getInt(advancedDrillDamage);
		advancedDrillHarvest = cfg.get("electric", "advanced_drill.harvest_level", advancedDrillHarvest).getInt(advancedDrillHarvest);
		advancedDrillEfficiency = cfg.getFloat("advanced_drill.efficiency", "electric", advancedDrillEfficiency, 0.5F, 100.0F, "Mining speed");

		cfg.save();
	}
}
