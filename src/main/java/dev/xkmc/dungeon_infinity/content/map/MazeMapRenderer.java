package dev.xkmc.dungeon_infinity.content.map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xkmc.dungeon_infinity.content.cap.MazePos;
import dev.xkmc.dungeon_infinity.init.reg.DIMeta;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

public class MazeMapRenderer {

	public static void renderMap(long seed, Player player, PoseStack pose, MultiBufferSource buffers, int light) {
		var pos = MazePos.map(player.blockPosition());
		var tex = MazeMapTextureManager.get().getDetail(seed, pos);
		var path = MazeMapTextureManager.get().getPath(seed, pos);
		var fog = MazeMapTextureManager.get().getFog(seed, pos);
		var visit = DIMeta.HISTORY.type().getOrCreate(player).getOrCreate(pos);
		tex.update(visit);
		path.update(visit);
		fog.update(visit);
		pose.pushPose();
		pose.translate(1.5f, 1.5f, 0);
		quad(pose, buffers, tex.id, light, 0xffffffff, -0.01f,
				0, 125, 0, 1, 125, 125, 1, 1, 125, 0, 1, 0, 0, 0, 0, 0);
		quad(pose, buffers, path.id, light, 0xffffffff, -0.02f,
				0, 125, 0, 1, 125, 125, 1, 1, 125, 0, 1, 0, 0, 0, 0, 0);
		pose.pushPose();
		pose.scale(5, 5, 1);
		if (!player.isCreative() || !player.isShiftKeyDown()) {
			quad(pose, buffers, fog.id, light, 0xffffffff, -0.02f,
					0, 25, 0, 1, 25, 25, 1, 1, 25, 0, 1, 0, 0, 0, 0, 0);
		}
		pose.popPose();

		for (int wp : visit.getAllWaypoints()) {
			int x = wp / 400 % 400;
			int z = wp % 400;
			pose.pushPose();
			pose.translate((x / 16 * 16 + 8) / 16f * 5f, (z / 16 * 16 + 8) / 16f * 5f, 0);
			float s = 127 / 128f;
			quad(pose, buffers, tex.id, light, MazeMapColors.P, -0.05f,
					0, 1, s, 1, 1, 0, 1, 1, 0, -1, 1, s, -1, 0, s, s);
			pose.popPose();
		}

		pose.translate(pos.px() / 16f * 5f, pos.pz() / 16f * 5f, 0);
		pose.scale(2, 2, 1);
		pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(player.getYRot()));
		pose.pushPose();
		pose.scale(1.5f, 1.5f, 1);
		float s = 127 / 128f;
		quad(pose, buffers, tex.id, light, 0xff000000, -0.03f,
				0, 1, s, 1, 1, -1, 1, 1, 0, -0.5f, 1, s, -1, -1, s, s);
		pose.popPose();
		quad(pose, buffers, tex.id, light, 0xffffffff, -0.04f,
				0, 1, s, 1, 1, -1, 1, 1, 0, -0.5f, 1, s, -1, -1, s, s);
		pose.popPose();
	}

	private static void quad(PoseStack pose, MultiBufferSource buffers, ResourceLocation texture, int light,
			int color, float z,
			float x0, float y0, float u0, float v0,
			float x1, float y1, float u1, float v1,
			float x2, float y2, float u2, float v2,
			float x3, float y3, float u3, float v3) {
		VertexConsumer vertices = buffers.getBuffer(RenderType.text(texture));
		Matrix4f matrix = pose.last().pose();
		vertices.addVertex(matrix, x0, y0, z).setColor(color).setUv(u0, v0).setLight(light);
		vertices.addVertex(matrix, x1, y1, z).setColor(color).setUv(u1, v1).setLight(light);
		vertices.addVertex(matrix, x2, y2, z).setColor(color).setUv(u2, v2).setLight(light);
		vertices.addVertex(matrix, x3, y3, z).setColor(color).setUv(u3, v3).setLight(light);
	}
}
