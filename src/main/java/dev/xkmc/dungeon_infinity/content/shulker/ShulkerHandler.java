package dev.xkmc.dungeon_infinity.content.shulker;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.items.ComponentItemHandler;

public class ShulkerHandler extends ComponentItemHandler {

	private final Runnable onChanged;

	public ShulkerHandler(ItemStack stack, DataComponentType<ItemContainerContents> component, int size, Runnable onChanged) {
		super(stack, component, size);
		this.onChanged = onChanged;
	}

	@Override
	protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
		onChanged.run();
	}
}
