package net.mcreator.extrasurvival.procedures;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

import net.mcreator.extrasurvival.init.ExtraSurvivalModBlocks;

public class WoodenCauldronOnTickUpdateProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
		if (world.getLevelData().isRaining() && world.canSeeSkyFromBelowWater(BlockPos.containing(x, y + 1, z))) {
			if (!world.isClientSide()) {
				BlockPos _bp = BlockPos.containing(x, y, z);
				BlockEntity _blockEntity = world.getBlockEntity(_bp);
				BlockState _bs = world.getBlockState(_bp);
				if (_blockEntity != null)
					_blockEntity.getPersistentData().putDouble("timeBuffer", (new Object() {
						public double getValue(LevelAccessor world, BlockPos pos, String tag) {
							BlockEntity blockEntity = world.getBlockEntity(pos);
							if (blockEntity != null)
								return blockEntity.getPersistentData().getDouble(tag);
							return -1;
						}
					}.getValue(world, BlockPos.containing(x, y, z), "timeBuffer") + 1));
				if (world instanceof Level _level)
					_level.sendBlockUpdated(_bp, _bs, _bs, 3);
			}
			if (new Object() {
				public double getValue(LevelAccessor world, BlockPos pos, String tag) {
					BlockEntity blockEntity = world.getBlockEntity(pos);
					if (blockEntity != null)
						return blockEntity.getPersistentData().getDouble(tag);
					return -1;
				}
			}.getValue(world, BlockPos.containing(x, y, z), "timeBuffer") >= 1200) {
				if (blockstate == ExtraSurvivalModBlocks.WOODEN_CAULDRON.get().defaultBlockState()) {
					world.setBlock(BlockPos.containing(x, y, z), ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_1.get().defaultBlockState(), 3);
				} else if (blockstate == ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_1.get().defaultBlockState()) {
					world.setBlock(BlockPos.containing(x, y, z), ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2.get().defaultBlockState(), 3);
				} else if (blockstate == ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2.get().defaultBlockState()) {
					world.setBlock(BlockPos.containing(x, y, z), ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get().defaultBlockState(), 3);
				}
				if (!world.isClientSide()) {
					BlockPos _bp = BlockPos.containing(x, y, z);
					BlockEntity _blockEntity = world.getBlockEntity(_bp);
					BlockState _bs = world.getBlockState(_bp);
					if (_blockEntity != null)
						_blockEntity.getPersistentData().putDouble("timeBuffer", 0);
					if (world instanceof Level _level)
						_level.sendBlockUpdated(_bp, _bs, _bs, 3);
				}
			}
		} else {
			if (!world.isClientSide()) {
				BlockPos _bp = BlockPos.containing(x, y, z);
				BlockEntity _blockEntity = world.getBlockEntity(_bp);
				BlockState _bs = world.getBlockState(_bp);
				if (_blockEntity != null)
					_blockEntity.getPersistentData().putDouble("timeBuffer", 0);
				if (world instanceof Level _level)
					_level.sendBlockUpdated(_bp, _bs, _bs, 3);
			}
		}
	}
}