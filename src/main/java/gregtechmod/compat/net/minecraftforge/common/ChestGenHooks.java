package gregtechmod.compat.net.minecraftforge.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import gregtechmod.compat.net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.SetCount;
import net.minecraft.world.storage.loot.functions.SetMetadata;
import net.minecraft.world.storage.loot.functions.SetNBT;
import net.minecraftforge.event.LootTableLoadEvent;

/**
 * 1.7.10 chest hook. Entries are applied to the matching 1.12.2 loot table when it loads.
 */
public final class ChestGenHooks {
	public static final String BONUS_CHEST = "bonusChest";
	public static final String DUNGEON_CHEST = "dungeonChest";
	public static final String PYRAMID_DESERT_CHEST = "pyramidDesertyChest";
	public static final String PYRAMID_JUNGLE_CHEST = "pyramidJungleChest";
	public static final String PYRAMID_JUNGLE_DISPENSER = "pyramidJungleDispenser";
	public static final String MINESHAFT_CORRIDOR = "mineshaftCorridor";
	public static final String VILLAGE_BLACKSMITH = "villageBlacksmith";
	public static final String STRONGHOLD_CROSSING = "strongholdCrossing";
	public static final String STRONGHOLD_CORRIDOR = "strongholdCorridor";
	public static final String STRONGHOLD_LIBRARY = "strongholdLibrary";

	private static final Map<String, ResourceLocation> TABLES = new HashMap<String, ResourceLocation>();
	private static final Map<String, ChestGenHooks> INFOS = new HashMap<String, ChestGenHooks>();
	private static final Map<String, List<WeightedRandomChestContent>> ITEMS = new HashMap<String, List<WeightedRandomChestContent>>();

	static {
		TABLES.put(BONUS_CHEST, LootTableList.CHESTS_SPAWN_BONUS_CHEST);
		TABLES.put(DUNGEON_CHEST, LootTableList.CHESTS_SIMPLE_DUNGEON);
		TABLES.put(PYRAMID_DESERT_CHEST, LootTableList.CHESTS_DESERT_PYRAMID);
		TABLES.put(PYRAMID_JUNGLE_CHEST, LootTableList.CHESTS_JUNGLE_TEMPLE);
		TABLES.put(PYRAMID_JUNGLE_DISPENSER, LootTableList.CHESTS_JUNGLE_TEMPLE_DISPENSER);
		TABLES.put(MINESHAFT_CORRIDOR, LootTableList.CHESTS_ABANDONED_MINESHAFT);
		TABLES.put(VILLAGE_BLACKSMITH, LootTableList.CHESTS_VILLAGE_BLACKSMITH);
		TABLES.put(STRONGHOLD_CROSSING, LootTableList.CHESTS_STRONGHOLD_CROSSING);
		TABLES.put(STRONGHOLD_CORRIDOR, LootTableList.CHESTS_STRONGHOLD_CORRIDOR);
		TABLES.put(STRONGHOLD_LIBRARY, LootTableList.CHESTS_STRONGHOLD_LIBRARY);
	}

	private final String category;
	private int min;
	private int max;

	private ChestGenHooks(String category) {
		this.category = category;
	}

	public static ChestGenHooks getInfo(String category) {
		ChestGenHooks info = INFOS.get(category);
		if (info == null) {
			info = new ChestGenHooks(category);
			INFOS.put(category, info);
		}
		return info;
	}

	public int getMin() {
		return min;
	}

	public int getMax() {
		return max;
	}

	public void setMin(int value) {
		this.min = value;
	}

	public void setMax(int value) {
		this.max = value;
	}

	public static void addItem(String category, WeightedRandomChestContent item) {
		List<WeightedRandomChestContent> list = ITEMS.get(category);
		if (list == null) {
			list = new ArrayList<WeightedRandomChestContent>();
			ITEMS.put(category, list);
		}
		list.add(item);
	}

	public static void apply(LootTableLoadEvent event) {
		String category = null;
		for (Map.Entry<String, ResourceLocation> entry : TABLES.entrySet()) {
			if (entry.getValue().equals(event.getName())) {
				category = entry.getKey();
				break;
			}
		}
		if (category == null) {
			return;
		}
		LootPool pool = event.getTable().getPool("main");
		if (pool == null) {
			return;
		}
		ChestGenHooks info = INFOS.get(category);
		if (info != null && (info.min != 0 || info.max != 0)) {
			RandomValueRange rolls = pool.getRolls();
			float nextMin = rolls.getMin() + info.min;
			float nextMax = rolls.getMax() + info.max;
			if (nextMax < nextMin) {
				nextMax = nextMin;
			}
			pool.setRolls(new RandomValueRange(nextMin, nextMax));
		}
		List<WeightedRandomChestContent> items = ITEMS.get(category);
		if (items == null) {
			return;
		}
		LootCondition[] noConditions = new LootCondition[0];
		int index = 0;
		for (WeightedRandomChestContent item : items) {
			ItemStack stack = item.theItemStack;
			if (stack == null || stack.isEmpty() || stack.getItem() == null) {
				continue;
			}
			List<LootFunction> functions = new ArrayList<LootFunction>();
			int minCount = item.theMinimumChanceToGenerateItem;
			int maxCount = item.theMaximumChanceToGenerateItem;
			if (minCount != 1 || maxCount != 1) {
				functions.add(new SetCount(noConditions, new RandomValueRange(minCount, maxCount)));
			}
			if (stack.getMetadata() != 0) {
				functions.add(new SetMetadata(noConditions, new RandomValueRange(stack.getMetadata())));
			}
			if (stack.hasTagCompound()) {
				functions.add(new SetNBT(noConditions, stack.getTagCompound().copy()));
			}
			pool.addEntry(new LootEntryItem(stack.getItem(), Math.max(1, item.itemWeight), 0, functions.toArray(new LootFunction[functions.size()]), noConditions, "gt_" + category + "_" + index));
			index++;
		}
	}
}
