package dev.xkmc.dungeon_infinity.content.shulker;

import dev.xkmc.l2menustacker.screen.source.PlayerSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class VirtualShulkerMenu extends AbstractContainerMenu {

	private static final int CONTAINER_SIZE = 27;

	public static VirtualShulkerMenu fromNetwork(MenuType<VirtualShulkerMenu> type, int containerId, Inventory inventory) {
		return new VirtualShulkerMenu(type, containerId, inventory, null, new ItemStackHandler(CONTAINER_SIZE));
	}

	private final @Nullable ItemStack focus;
	private final @Nullable PlayerSlot<?> playerSlot;
	private final IItemHandlerModifiable container;

	public VirtualShulkerMenu(MenuType<VirtualShulkerMenu> type, int containerId, Inventory inventory,
			PlayerSlot<?> slot, ItemStack stack, Runnable onChanged) {
		this(type, containerId, inventory, slot,
				new ShulkerHandler(stack, DataComponents.CONTAINER, CONTAINER_SIZE, onChanged));
	}

	private VirtualShulkerMenu(MenuType<VirtualShulkerMenu> type, int containerId, Inventory inventory,
			@Nullable PlayerSlot<?> slot, IItemHandlerModifiable container) {
		super(type, containerId);
		focus = slot == null ? null : slot.getItem(inventory.player);
		playerSlot = slot;
		this.container = container;
		for (int y = 0; y < 3; y++) {
			for (int x = 0; x < 9; x++) {
				addSlot(new ShulkerBoxSlot(container, x + y * 9, 8 + x * 18, 18 + y * 18));
			}
		}
		for (int y = 0; y < 3; y++) {
			for (int x = 0; x < 9; x++) {
				addPlayerSlot(inventory, x + (y + 1) * 9, 8 + x * 18, 84 + y * 18);
			}
		}
		for (int x = 0; x < 9; x++) {
			addPlayerSlot(inventory, x, 8 + x * 18, 142);
		}
	}

	private void addPlayerSlot(Inventory inventory, int index, int x, int y) {
		addSlot(new Slot(inventory, index, x, y) {
			@Override
			public boolean mayPickup(Player player) {
				return getItem() != focus && super.mayPickup(player);
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return getItem() != focus && super.mayPlace(stack);
			}
		});
	}

	@Override
	public boolean stillValid(Player player) {
		return player.isAlive() && (focus == null || playerSlot != null && focus == playerSlot.getItem(player));
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player player) {
		if (!stillValid(player)) return;
		// Number-key and offhand swaps can take an item from a slot other than the clicked slot.
		if (clickType == ClickType.SWAP && focus != null && button >= 0
				&& button < player.getInventory().getContainerSize()
				&& player.getInventory().getItem(button) == focus) return;
		super.clicked(slotId, button, clickType, player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		if (!stillValid(player) || slotIndex < 0 || slotIndex >= slots.size()) return ItemStack.EMPTY;
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();
		int size = container.getSlots();
		if (slotIndex < size) {
			if (!moveItemStackTo(stack, size, slots.size(), true)) return ItemStack.EMPTY;
		} else if (!moveItemStackTo(stack, 0, size, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
		else slot.setChanged();
		if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
		slot.onTake(player, stack);
		return original;
	}
}
