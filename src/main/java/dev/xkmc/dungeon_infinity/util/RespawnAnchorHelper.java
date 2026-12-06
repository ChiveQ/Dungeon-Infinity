package dev.xkmc.dungeon_infinity.util;

import dev.xkmc.dungeon_infinity.content.cap.MazeHistory;
import dev.xkmc.dungeon_infinity.content.cap.MazePos;
import dev.xkmc.dungeon_infinity.content.packet.AddWaypointToClient;
import dev.xkmc.dungeon_infinity.init.DungeonInfinity;
import dev.xkmc.dungeon_infinity.init.data.DIDimensionGen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;

public class RespawnAnchorHelper {

	public static void setSpawn(ServerPlayer sp, BlockPos pos) {
		var state = sp.level().getBlockState(pos);
		if (!state.is(Blocks.RESPAWN_ANCHOR) || !RespawnAnchorBlock.canSetSpawn(sp.level()))
			return;
		var dim = sp.level().dimension();
		BlockPos prevPos = sp.getRespawnPosition();
		if (prevPos == null || !prevPos.equals(pos) || !sp.getRespawnDimension().equals(dim)) {
			sp.setRespawnPosition(dim, pos, 0, false, true);
			sp.level().playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
	}

	public static void recharge(ServerPlayer sp) {
		BlockPos pos = sp.getRespawnPosition();
		if (pos == null) return;
		if (!sp.getRespawnDimension().equals(sp.level().dimension())) return;
		if (pos.distManhattan(sp.blockPosition()) > 8) return;
		var state = sp.level().getBlockState(pos);
		if (!state.is(Blocks.RESPAWN_ANCHOR)) return;
		if (state.getValue(RespawnAnchorBlock.CHARGE) >= 4) return;
		RespawnAnchorBlock.charge(sp, sp.level(), pos, state);
	}

	public static void whileInMaze(MazeHistory data, ServerPlayer sp) {
		BlockPos pos = sp.getRespawnPosition();
		if (pos == null) return;
		if (!sp.getRespawnDimension().equals(DIDimensionGen.DIMENSION_MAZE)) {
			data.prevHome = MazeHistory.RespawnData.of(sp);
			sp.setRespawnPosition(Level.OVERWORLD, null, 0, false, false);
		} else {
			data.lastWaypoint = pos;
			var mp = MazePos.map(pos);
			var pmp = MazePos.map(sp.blockPosition());
			if (mp.key() == pmp.key()) {
				if (data.getOrCreate(mp).addWaypoint(mp.px(), pos.getY() % 16, mp.pz())) {
					DungeonInfinity.HANDLER.toClientPlayer(new AddWaypointToClient(pos), sp);
				}
			}
		}
	}

	public static void whileOutOfMaze(MazeHistory data, ServerPlayer sp) {
		BlockPos pos = sp.getRespawnPosition();
		if (pos != null) {
			if (sp.getRespawnDimension().equals(DIDimensionGen.DIMENSION_MAZE)) {
				if (data.prevHome == null) {
					sp.setRespawnPosition(Level.OVERWORLD, null, 0, false, false);
				} else {
					data.prevHome.apply(sp, false);
				}
				data.prevHome = null;
			} else if (data.prevHome != null) {
				data.prevHome = null;
			}
		} else if (data.prevHome != null) {
			data.prevHome.apply(sp, false);
			data.prevHome = null;
		}
	}

}
