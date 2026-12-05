package dev.xkmc.dungeon_infinity.content.buff.special;

import dev.xkmc.dungeon_infinity.content.buff.core.ConsumableBuff;
import dev.xkmc.dungeon_infinity.content.buff.core.MazeBuff;
import dev.xkmc.dungeon_infinity.init.data.DILang;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class InsuranceBuff extends ConsumableBuff {

	private final List<ItemStack> items;
	private final int exp;

	public InsuranceBuff(ResourceLocation id, int max, int exp, List<ItemStack> items) {
		super(id, max);
		this.exp = exp;
		this.items = items.stream().map(ItemStack::copy).toList();
	}
	public void onRevive(ServerPlayer sp, int lv) {
		removeOne(sp);
		sp.giveExperiencePoints(exp);
		for (var e : items) {
			sp.getInventory().placeItemBackInInventory(e.copy());
		}
	}

	@Override
	public List<Component> getDetail(int lv) {
		List<Component> ans = new ArrayList<>(super.getDetail(lv));
		for (ItemStack item : items)
			ans.add(Component.literal("- ").append(Component.translatable("item.container.item_count",
					item.getHoverName(), item.getCount())));
		ans.add(Component.literal("- ").append(DILang.EXP.get(exp)));
		return ans;
	}

}
