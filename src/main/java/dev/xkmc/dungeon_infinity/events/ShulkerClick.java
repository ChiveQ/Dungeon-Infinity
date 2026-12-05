package dev.xkmc.dungeon_infinity.events;

import dev.xkmc.dungeon_infinity.content.shulker.VirtualShulkerMenu;
import dev.xkmc.dungeon_infinity.init.reg.DIMeta;
import dev.xkmc.l2menustacker.click.writable.ClickedPlayerSlotResult;
import dev.xkmc.l2menustacker.click.writable.WritableStackClickHandler;
import dev.xkmc.l2menustacker.init.L2MenuStacker;
import dev.xkmc.l2menustacker.screen.base.ScreenTracker;
import dev.xkmc.l2menustacker.screen.packets.CacheMouseToClient;
import dev.xkmc.l2menustacker.screen.source.EnderSource;
import dev.xkmc.l2menustacker.screen.source.InventorySource;
import dev.xkmc.l2menustacker.screen.source.SimpleSlotData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public class ShulkerClick extends WritableStackClickHandler {

	public ShulkerClick(ResourceLocation rl) {
		super(rl);
	}

	@Override
	protected void handle(ServerPlayer sp, ClickedPlayerSlotResult slot) {
		var ps = slot.slot();
		if (!(ps.data() instanceof SimpleSlotData data)) return;
		Container source;
		if (ps.type() instanceof InventorySource) source = sp.getInventory();
		else if (ps.type() instanceof EnderSource) source = sp.getEnderChestInventory();
		else return;
		if (data.slot() < 0 || data.slot() >= source.getContainerSize()) return;
		ItemStack stack = source.getItem(data.slot());
		if (!isAllowed(stack)) return;
		if (!stack.has(DataComponents.CONTAINER)) {
			stack.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
			source.setChanged();
		}

		ScreenTracker.onServerOpen(sp);
		L2MenuStacker.PACKET_HANDLER.toClientPlayer(new CacheMouseToClient(), sp);
		sp.openMenu(new SimpleMenuProvider((wid, inv, pl) -> new VirtualShulkerMenu(
				DIMeta.SHULKER.get(), wid, inv, ps, stack, () -> {
					source.setChanged();
					slot.container().update();
				}), stack.getHoverName()));
	}

	@Override
	public boolean isAllowed(ItemStack stack) {
		return stack.getCount() == 1 && stack.getItem() instanceof BlockItem item
				&& item.getBlock() instanceof ShulkerBoxBlock;
	}
}
