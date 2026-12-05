package dev.xkmc.dungeon_infinity.content.block.positioner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PositionerRenderer implements BlockEntityRenderer<PositionerBlockEntity> {

	private static final float RED = 127 / 255f;
	private static final float GREEN = 205 / 255f;
	private static final float BLUE = 224 / 255f;

	public PositionerRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public boolean shouldRenderOffScreen(PositionerBlockEntity blockEntity) {
		return true;
	}

	@Override
	public AABB getRenderBoundingBox(PositionerBlockEntity blockEntity) {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && player.getAbilities().instabuild
				? new AABB(blockEntity.getBlockPos()).inflate(48.0)
				: new AABB(blockEntity.getBlockPos());
	}

	@Override
	public int getViewDistance() {
		return 48;
	}

	@Override
	public boolean shouldRender(PositionerBlockEntity blockEntity, Vec3 cameraPos) {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && player.getAbilities().instabuild
				&& BlockEntityRenderer.super.shouldRender(blockEntity, cameraPos);
	}

	@Override
	public void render(PositionerBlockEntity blockEntity, float partialTick, PoseStack poseStack,
			MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || !player.getAbilities().instabuild) return;

		BlockPos origin = blockEntity.getBlockPos();
		VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());
		for (BlockPos target : blockEntity.getTargets()) {
			BlockPos relative = target.subtract(origin);
			AABB box = new AABB(relative.getX() - 1, relative.getY(), relative.getZ() - 1,
					relative.getX() + 2, relative.getY() + 3, relative.getZ() + 2).inflate(-0.03125);
			LevelRenderer.renderLineBox(poseStack, lines, box, RED, GREEN, BLUE, 1.0f);
		}
	}
}
