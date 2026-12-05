package dev.xkmc.dungeon_infinity.content.buff.special;

import dev.xkmc.dungeon_infinity.content.buff.core.MazeBuff;
import dev.xkmc.dungeon_infinity.init.data.DILang;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ExtraRewardBuff extends MazeBuff {

	private final List<ItemStack> items;
	private final int exp;

	public ExtraRewardBuff(ResourceLocation id, int max, int exp, List<ItemStack> items) {
		super(id, max);
		this.exp = exp;
		this.items = items.stream().map(ItemStack::copy).toList();
	}

	@Override
	public void onDefeat(ServerPlayer sp, int lv, int size) {
		sp.giveExperiencePoints(exp * lv);
		for (int i = 0; i < lv * size; i++) {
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
		ans.add(Component.literal("- ").append(DILang.EXP.get(exp * lv)));
		return ans;
	}

}
