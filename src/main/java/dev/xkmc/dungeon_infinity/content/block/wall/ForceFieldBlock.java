package dev.xkmc.dungeon_infinity.content.block.wall;

import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.providers.RegistrateItemModelProvider;
import dev.xkmc.dungeon_infinity.content.cap.MazePos;
import dev.xkmc.dungeon_infinity.init.reg.DIMeta;
import dev.xkmc.l2modularblock.core.BlockTemplates;
import dev.xkmc.l2modularblock.core.DelegateBlock;
import dev.xkmc.l2modularblock.core.DelegateBlockImpl;
import dev.xkmc.l2modularblock.core.VoxelBuilder;
import dev.xkmc.l2modularblock.mult.PlacementBlockMethod;
import dev.xkmc.l2modularblock.one.ShapeBlockMethod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import org.jetbrains.annotations.Nullable;

public class ForceFieldBlock implements PlacementBlockMethod, ShapeBlockMethod {

	public static DelegateBlock createBlock(BlockBehaviour.Properties p) {
		return new DelegateBlockImpl(p, BlockTemplates.ALL_DIRECTION, new ForceFieldBlock()) {
			@Override
			protected boolean isPathfindable(BlockState state, PathComputationType type) {
				return true;
			}
		};
	}

	public static VoxelShape[] SHAPES = new VoxelShape[6];

	static {
		var vox = new VoxelBuilder(0, 0, 0, 16, 16, 1);
		for (var dir : Direction.values()) {
			if (dir == Direction.UP)
				SHAPES[dir.ordinal()] = Block.box(0, 15, 0, 16, 16, 16);
			else if (dir == Direction.DOWN)
				SHAPES[dir.ordinal()] = Block.box(0, 0, 0, 16, 1, 16);
			else SHAPES[dir.ordinal()] = vox.rotateFromNorth(dir);
		}
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockState state, BlockPlaceContext context) {
		return state.setValue(BlockTemplates.FACING, context.getNearestLookingDirection().getOpposite());
	}

	@Override
	public @Nullable VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		var entity = ctx instanceof EntityCollisionContext ecc ? ecc.getEntity() : null;
		if (entity instanceof LivingEntity e) {
			if (e instanceof Player player) {
				var mp = MazePos.map(player.blockPosition());
				if (DIMeta.HISTORY.type().getOrCreate(player).getOrCreate(mp).isDefeated(mp)) {
					return Shapes.empty();
				}
			}
			var cen = e.position().subtract(pos.getCenter()).multiply(1, 0, 1);
			var dir = Vec3.atLowerCornerOf(state.getValue(BlockStateProperties.FACING).getNormal());
			return cen.dot(dir) > 0 ? Shapes.block() : Shapes.empty();
		}
		return SHAPES[state.getValue(BlockStateProperties.FACING).ordinal()];
	}

	@Override
	public @Nullable VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPES[state.getValue(BlockStateProperties.FACING).ordinal()];
	}

	public static class Model {

		public static void buildModel(DataGenContext<Block, DelegateBlock> ctx, RegistrateBlockstateProvider pvd) {
			ModelFile model = pvd.models().singleTexture(ctx.getName(),
					pvd.mcLoc("block/template_single_face"), pvd.modLoc("block/" + ctx.getName()));
			pvd.getVariantBuilder(ctx.get()).forAllStates(state -> {
				Direction dir = state.getValue(BlockStateProperties.FACING);
				return ConfiguredModel.builder()
						.modelFile(model)
						.rotationX(dir == Direction.DOWN ? 90 : dir == Direction.UP ? 270 : 0)
						.rotationY(dir.getAxis().isVertical() ? 0 : (((int) dir.toYRot()) + 180) % 360)
						.build();
			});
		}

		public static void buildItem(DataGenContext<Item, BlockItem> ctx, RegistrateItemModelProvider pvd) {
			pvd.cubeAll(ctx.getName(), pvd.modLoc("block/" + ctx.getName()));
		}
	}


}
