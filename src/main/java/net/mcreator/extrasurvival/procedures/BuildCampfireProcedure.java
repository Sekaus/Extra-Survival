package net.mcreator.extrasurvival.procedures;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.Advancement;

import net.mcreator.extrasurvival.init.ExtraSurvivalModBlocks;

public class BuildCampfireProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		double logCount = 0;
		logCount = blockstate.getBlock().getStateDefinition().getProperty("log_count") instanceof IntegerProperty _getip1 ? blockstate.getValue(_getip1) : -1;
		if (logCount > 0) {
			if (logCount == 1) {
				world.setBlock(BlockPos.containing(x, y, z), ExtraSurvivalModBlocks.CAMPFIRE_2.get().defaultBlockState(), 3);
			} else if (logCount == 2) {
				world.setBlock(BlockPos.containing(x, y, z), ExtraSurvivalModBlocks.CAMPFIRE_3.get().defaultBlockState(), 3);
			} else if (logCount == 3) {
				world.setBlock(BlockPos.containing(x, y, z), Blocks.CAMPFIRE.defaultBlockState(), 3);
				{
					BlockPos _pos = BlockPos.containing(x, y, z);
					BlockState _bs = world.getBlockState(_pos);
					if (_bs.getBlock().getStateDefinition().getProperty("lit") instanceof BooleanProperty _booleanProp)
						world.setBlock(_pos, _bs.setValue(_booleanProp, false), 3);
				}
				if (entity instanceof ServerPlayer _player) {
					Advancement _adv = _player.server.getAdvancements().getAdvancement(ResourceLocation.parse("extra_survival:build_your_first_capfire"));
					AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
					if (!_ap.isDone()) {
						for (String criteria : _ap.getRemainingCriteria())
							_player.getAdvancements().award(_adv, criteria);
					}
				}
			}
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.parse("block.wood.place")), SoundSource.BLOCKS, 1, 1);
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.parse("block.wood.place")), SoundSource.BLOCKS, 1, 1, false);
				}
			}
			itemstack.shrink(1);
		} else {
			if ((world.getBlockState(BlockPos.containing(x, y + 1, z))) == Blocks.AIR.defaultBlockState()) {
				world.setBlock(BlockPos.containing(x, y + 1, z), ExtraSurvivalModBlocks.CAMPFIRE_1.get().defaultBlockState(), 3);
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.parse("block.wood.place")), SoundSource.BLOCKS, 1, 1);
					} else {
						_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.parse("block.wood.place")), SoundSource.BLOCKS, 1, 1, false);
					}
				}
				itemstack.shrink(1);
			}
		}
	}
}