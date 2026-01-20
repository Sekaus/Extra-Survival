/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.extrasurvival.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;

import net.mcreator.extrasurvival.block.entity.WoodenCauldronLevel2BlockEntity;
import net.mcreator.extrasurvival.block.entity.WoodenCauldronLevel1BlockEntity;
import net.mcreator.extrasurvival.block.entity.WoodenCauldronBlockEntity;
import net.mcreator.extrasurvival.block.entity.BaitBlockEntity;
import net.mcreator.extrasurvival.ExtraSurvivalMod;

public class ExtraSurvivalModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ExtraSurvivalMod.MODID);
	public static final RegistryObject<BlockEntityType<WoodenCauldronBlockEntity>> WOODEN_CAULDRON = register("wooden_cauldron", ExtraSurvivalModBlocks.WOODEN_CAULDRON, WoodenCauldronBlockEntity::new);
	public static final RegistryObject<BlockEntityType<WoodenCauldronLevel1BlockEntity>> WOODEN_CAULDRON_LEVEL_1 = register("wooden_cauldron_level_1", ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_1, WoodenCauldronLevel1BlockEntity::new);
	public static final RegistryObject<BlockEntityType<WoodenCauldronLevel2BlockEntity>> WOODEN_CAULDRON_LEVEL_2 = register("wooden_cauldron_level_2", ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2, WoodenCauldronLevel2BlockEntity::new);
	public static final RegistryObject<BlockEntityType<BaitBlockEntity>> BAIT = register("bait", ExtraSurvivalModBlocks.BAIT, BaitBlockEntity::new);

	// Start of user code block custom block entities
	// End of user code block custom block entities
	private static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> register(String registryname, RegistryObject<Block> block, BlockEntityType.BlockEntitySupplier<T> supplier) {
		return REGISTRY.register(registryname, () -> BlockEntityType.Builder.of(supplier, block.get()).build(null));
	}
}