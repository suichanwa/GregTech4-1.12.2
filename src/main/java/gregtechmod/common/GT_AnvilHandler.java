package gregtechmod.common;

import java.util.Map;

import gregtechmod.api.items.GT_Tool_Item;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 1.12.2 replacement for the 1.7 {@code AnvilTransformer}. Forge posts
 * {@link AnvilUpdateEvent} from {@code ContainerRepair.updateRepairOutput}.
 * Setting the output replaces the vanilla result.
 */
public final class GT_AnvilHandler {
	private GT_AnvilHandler() {}

	@SubscribeEvent
	public static void onAnvilUpdate(AnvilUpdateEvent event) {
		ItemStack left = event.getLeft();
		ItemStack right = event.getRight();
		if (left.isEmpty() || right.isEmpty()) return;
		if (!(left.getItem() instanceof GT_Tool_Item)) return;
		GT_Tool_Item tool = (GT_Tool_Item) left.getItem();
		if (right.getItem() == Items.ENCHANTED_BOOK) {
			applyBook(event, tool, left, right);
			return;
		}
		if (left.getItem() != right.getItem()) return;
		int max = left.getMaxDamage();
		if (max <= 0) return;
		int remain = (max - left.getItemDamage()) + (max - right.getItemDamage()) + max * 12 / 100;
		int damage = max - remain;
		if (damage < 0) damage = 0;
		if (damage >= max) return;
		ItemStack out = left.copy();
		out.setCount(1);
		out.setItemDamage(damage);
		event.setOutput(out);
		if (event.getCost() < 1) event.setCost(1);
		event.setMaterialCost(1);
	}

	private static void applyBook(AnvilUpdateEvent event, GT_Tool_Item tool, ItemStack left, ItemStack book) {
		Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(book);
		if (enchants.size() != 1) return;
		Map.Entry<Enchantment, Integer> entry = enchants.entrySet().iterator().next();
		if (!tool.checkEnchant(entry.getKey(), left)) return;
		ItemStack out = left.copy();
		out.addEnchantment(entry.getKey(), entry.getValue().intValue());
		event.setOutput(out);
		if (event.getCost() < 1) event.setCost(1);
		event.setMaterialCost(1);
	}
}
