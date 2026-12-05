package dev.xkmc.dungeon_infinity.content.buff.core;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ItemBuff extends MazeBuff {

	private final List<ItemStack> items;

	public ItemBuff(ResourceLocation id, int max, List<ItemStack> items) {
		super(id, max);
		this.items = items.stream().map(ItemStack::copy).toList();
	}

	@Override
	public void onApply(ServerPlayer sp, int lv) {
		for (int i = 0; i < lv; i++) {
			for (var e : items) {
				sp.getInventory().placeItemBackInInventory(e.copy());
			}
		}
	}

	@Override
	public List<Component> getDetail(int lv) {
		List<Component> ans = new ArrayList<>(super.getDetail(lv));
		for (ItemStack item : items)
			ans.add(Component.literal("- ").append(Component.translatable("item.container.item_count",
					item.getHoverName(), item.getCount() * lv)));
		return ans;
	}

}
