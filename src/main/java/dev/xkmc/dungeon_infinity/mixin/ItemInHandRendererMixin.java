package dev.xkmc.dungeon_infinity.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.xkmc.dungeon_infinity.content.item.MazeMapItem;
import dev.xkmc.dungeon_infinity.content.map.MazeMapRenderer;
import dev.xkmc.dungeon_infinity.init.data.DIDimensionGen;
import dev.xkmc.dungeon_infinity.init.reg.DIItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

	@Shadow
	private ItemStack offHandItem;

	@Shadow
	protected abstract void renderTwoHandedMap(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
			float pitch, float height, float swingProgress);

	@Shadow
	protected abstract void renderOneHandedMap(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
			float height, HumanoidArm arm, float swingProgress, ItemStack map);

	@Shadow
	@Final
	private static RenderType MAP_BACKGROUND;

	@Shadow
	@Final
	private static RenderType MAP_BACKGROUND_CHECKERBOARD;

	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	public void dungeon_infinity$renderArmWithMap(AbstractClientPlayer player, float partialTick, float pitch,
			InteractionHand hand, float swingProgress, ItemStack stack, float height, PoseStack pose,
			MultiBufferSource buffers, int packedLight, CallbackInfo ci) {
		if (player.isScoping() || !(stack.getItem() instanceof MazeMapItem)) return;
		boolean mainHand = hand == InteractionHand.MAIN_HAND;
		HumanoidArm arm = mainHand ? player.getMainArm() : player.getMainArm().getOpposite();
		pose.pushPose();
		if (mainHand && offHandItem.isEmpty()) {
			renderTwoHandedMap(pose, buffers, packedLight, pitch, height, swingProgress);
		} else {
			renderOneHandedMap(pose, buffers, packedLight, height, arm, swingProgress, stack);
		}
		pose.popPose();
		ci.cancel();
	}

	@Inject(method = "renderMap", at = @At("HEAD"), cancellable = true)
	public void dungeon_infinity$renderMap(PoseStack pose, MultiBufferSource buffers, int packedLight,
			ItemStack stack, CallbackInfo ci) {
		if (!(stack.getItem() instanceof MazeMapItem)) return;
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(180.0F));
		pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
		pose.scale(0.38F, 0.38F, 0.38F);
		pose.translate(-0.5F, -0.5F, 0.0F);
		pose.scale(0.0078125F, 0.0078125F, 0.0078125F);

		var level = Minecraft.getInstance().level;
		var player = Minecraft.getInstance().player;
		Long seed = null;
		if (level != null && player != null
				&& level.dimension().location().equals(DIDimensionGen.LEVEL_MAZE.location())) {
			seed = stack.get(DIItems.SEED.get());
		}
		MapId mapId = stack.get(DataComponents.MAP_ID);
		MapItemSavedData mapData = level == null ? null : net.minecraft.world.item.MapItem.getSavedData(stack, level);
		VertexConsumer background = buffers.getBuffer(mapData == null ? MAP_BACKGROUND : MAP_BACKGROUND_CHECKERBOARD);
		Matrix4f matrix = pose.last().pose();
		background.addVertex(matrix, -7.0F, 135.0F, 0.0F).setColor(-1).setUv(0.0F, 1.0F).setLight(packedLight);
		background.addVertex(matrix, 135.0F, 135.0F, 0.0F).setColor(-1).setUv(1.0F, 1.0F).setLight(packedLight);
		background.addVertex(matrix, 135.0F, -7.0F, 0.0F).setColor(-1).setUv(1.0F, 0.0F).setLight(packedLight);
		background.addVertex(matrix, -7.0F, -7.0F, 0.0F).setColor(-1).setUv(0.0F, 0.0F).setLight(packedLight);
		if (seed != null && player != null) {
			MazeMapRenderer.renderMap(seed, player, pose, buffers, packedLight);
		} else if (mapData != null && mapId != null && level != null) {
			Minecraft.getInstance().gameRenderer.getMapRenderer().render(pose, buffers, mapId, mapData, false, packedLight);
		}
		pose.popPose();
		ci.cancel();
	}
}
