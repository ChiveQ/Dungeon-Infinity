package dev.xkmc.dungeon_infinity.content.map;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.xkmc.dungeon_infinity.content.cap.MazeHistory;
import dev.xkmc.dungeon_infinity.content.cap.MazePos;
import dev.xkmc.dungeon_infinity.init.reg.DIMeta;
import dev.xkmc.l2core.util.TooltipHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

public interface MapUI {

	default void renderMap(Player player, GuiGraphics g, long seed, MazePos pos, float x0, float y0, float rate, boolean renderPlayer) {
		var tex = MazeMapTextureManager.get().getDetail(seed, pos);
		var path = MazeMapTextureManager.get().getPath(seed, pos);
		var fog = MazeMapTextureManager.get().getFog(seed, pos);
		var visit = DIMeta.HISTORY.type().getOrCreate(player).getOrCreate(pos);
		tex.update(visit);
		path.update(visit);
		fog.update(visit);
		g.pose().pushPose();
		g.pose().translate(x0, y0, 0);
		g.pose().scale(rate, rate, 1.0f);
		g.pose().translate(-63, -63, 0);
		doCustomTransform(g, pos);
		g.blit(tex.id, 0, 0, 0, 0.0F, 0.0F, 125, 125, 128, 128);
		g.blit(path.id, 0, 0, 0, 0.0F, 0.0F, 125, 125, 128, 128);
		g.pose().pushPose();
		g.pose().scale(5, 5, 1);
		if (!player.isCreative() || !player.isShiftKeyDown()) {
			g.blit(fog.id, 0, 0, 0, 0.0F, 0.0F, 25, 25, 32, 32);
		}
		g.pose().popPose();
		if (renderPlayer) renderPlayer(player, g, pos);
		renderWaypoints(g, visit);
		g.pose().popPose();
	}

	default void doCustomTransform(GuiGraphics g, MazePos pos) {}

	default void renderPlayer(Player player, GuiGraphics g, MazePos pos) {
		g.pose().pushPose();
		g.pose().translate(pos.px() / 16f * 5f, pos.pz() / 16f * 5f, 0);
		g.pose().scale(2, 2, 1);
		g.pose().mulPose(Axis.ZP.rotationDegrees(player.getYRot()));
		float pulseTime = ((int) (System.currentTimeMillis() % 2000)) / 2000f;
		float pulse = 1 + (Mth.sin(pulseTime * Mth.TWO_PI) + 1) / 2 * 0.2f;
		g.pose().scale(pulse, pulse, 1);
		drawQuad(g, 0, 1, 1, -1, 0, -0.5f, -1, -1, 0xff000000);
		g.pose().pushPose();
		g.pose().scale(1.5f, 1.5f, 1);
		drawQuad(g, 0, 1, 1, -1, 0, -0.5f, -1, -1, 0xffffffff);
		g.pose().popPose();
		g.pose().popPose();
	}

	default void drawWaypointMark(GuiGraphics graphics, int color) {
		drawQuad(graphics, 0, -1, 1, 0, 0, 1, -1, 0, color);
	}

	default void renderWaypoints(GuiGraphics g, MazeHistory.Visit visit) {
		for (int wp : visit.getAllWaypoints()) {
			int x = wp / 400 % 400;
			int z = wp % 400;
			x = x / 16 * 16 + 8;
			z = z / 16 * 16 + 8;
			g.pose().pushPose();
			g.pose().translate(x / 16f * 5f, z / 16f * 5f, 0);
			drawWaypointMark(g, MazeMapColors.P);
			g.pose().popPose();
		}
	}

	private static void drawQuad(GuiGraphics graphics,
			float x0, float y0, float x1, float y1,
			float x2, float y2, float x3, float y3, int color) {
		Matrix4f pose = graphics.pose().last().pose();
		VertexConsumer vertices = graphics.bufferSource().getBuffer(RenderType.gui());
		vertices.addVertex(pose, x0, y0, 0).setColor(color);
		vertices.addVertex(pose, x1, y1, 0).setColor(color);
		vertices.addVertex(pose, x2, y2, 0).setColor(color);
		vertices.addVertex(pose, x3, y3, 0).setColor(color);
		graphics.flush();
	}
}
