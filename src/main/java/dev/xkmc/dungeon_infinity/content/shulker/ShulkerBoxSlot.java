package dev.xkmc.dungeon_infinity.content.shulker;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerCopySlot;

public class ShulkerBoxSlot extends ItemHandlerCopySlot {

	public ShulkerBoxSlot(IItemHandler handler, int slot, int x, int y) {
		super(handler, slot, x, y);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return stack.canFitInsideContainerItems() && super.mayPlace(stack);
	}
}
