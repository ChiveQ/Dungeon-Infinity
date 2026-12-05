package dev.xkmc.dungeon_infinity.content.shulker;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record InvClientTooltip(InvTooltip inv) implements ClientTooltipComponent {

	public static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("container/slot");

	@Override
	public int getHeight() {
		return inv.h() * 18 + 2;
	}

	@Override
	public int getWidth(Font font) {
		return 18 * inv.w();
	}

	@Override
	public void renderImage(Font font, int x, int y, GuiGraphics g) {
		var list = inv.cont();
		for (int i = 0; i < inv.w() * inv.h(); i++) {
			var stack = i >= list.getSlots() ? ItemStack.EMPTY : list.getStackInSlot(i);
			renderSlot(font, x + i % inv.w() * 18,
					y + i / inv.w() * 18, g, stack);
		}
	}

	private void renderSlot(Font font, int x, int y, GuiGraphics g, ItemStack stack) {
		this.blit(g, x, y);
		if (!stack.isEmpty()) {
			g.renderItem(stack, x + 1, y + 1, 0);
			g.renderItemDecorations(font, stack, x + 1, y + 1);
		}
	}

	private void blit(GuiGraphics g, int x, int y) {
		g.blitSprite(TEXTURE_LOCATION, x, y, 18, 18);
	}

}
