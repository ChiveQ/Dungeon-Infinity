package dev.xkmc.dungeon_infinity.events;

import dev.xkmc.dungeon_infinity.content.buff.core.AllBuffs;
import dev.xkmc.dungeon_infinity.content.cap.MazeHistory;
import dev.xkmc.dungeon_infinity.init.DungeonInfinity;
import dev.xkmc.dungeon_infinity.init.reg.DIMeta;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = DungeonInfinity.MODID)
public class BuffEventHandlers {

	@Nullable
	private static ItemStack getRepairItem(ItemStack stack) {
		Ingredient ing = null;
		Item item = stack.getItem();
		if (item instanceof TieredItem tiered) {
			ing = tiered.getTier().getRepairIngredient();
		} else if (item instanceof ArmorItem armor) {
			ing = armor.getMaterial().value().repairIngredient().get();
		} else if (item instanceof ShieldItem) {
			return new ItemStack(Items.OAK_PLANKS);
		} else if (item instanceof ElytraItem) {
			return new ItemStack(Items.PHANTOM_MEMBRANE);
		} else if (item instanceof MaceItem) {
			return new ItemStack(Items.BREEZE_ROD);
		}
		if (ing == null || ing.isEmpty()) return null;
		ItemStack[] items = ing.getItems();
		if (items.length == 0) return null;
		return items[0].copyWithCount(1);
	}

	@SubscribeEvent
	public static void pickup(ItemEntityPickupEvent.Pre event) {
		var player = event.getPlayer();
		if (!MazeHistory.inMazeDim(player)) return;
		var data = DIMeta.HISTORY.type().getOrCreate(player);
		if (data.buff.buffs.getOrDefault(AllBuffs.HEARTHEART.id, 0) <= 0) return;
		var stack = event.getItemEntity().getItem();
		if (stack.has(DataComponents.UNBREAKABLE)) return;
		ItemStack repairItem = getRepairItem(stack);
		if (repairItem == null || repairItem.isEmpty()) return;
		event.getItemEntity().setItem(repairItem);
		event.setCanPickup(TriState.FALSE);
	}

}
