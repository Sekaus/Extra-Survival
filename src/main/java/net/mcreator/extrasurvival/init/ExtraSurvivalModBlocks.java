/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.extrasurvival.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.block.Block;

import net.mcreator.extrasurvival.block.WoodenCauldronLevel3Block;
import net.mcreator.extrasurvival.block.WoodenCauldronLevel2Block;
import net.mcreator.extrasurvival.block.WoodenCauldronLevel1Block;
import net.mcreator.extrasurvival.block.WoodenCauldronBlock;
import net.mcreator.extrasurvival.block.Campfire3Block;
import net.mcreator.extrasurvival.block.Campfire2Block;
import net.mcreator.extrasurvival.block.Campfire1Block;
import net.mcreator.extrasurvival.block.BaitBlock;
import net.mcreator.extrasurvival.ExtraSurvivalMod;

public class ExtraSurvivalModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, ExtraSurvivalMod.MODID);
	public static final RegistryObject<Block> WOODEN_CAULDRON = REGISTRY.register("wooden_cauldron", () -> new WoodenCauldronBlock());
	public static final RegistryObject<Block> WOODEN_CAULDRON_LEVEL_1 = REGISTRY.register("wooden_cauldron_level_1", () -> new WoodenCauldronLevel1Block());
	public static final RegistryObject<Block> WOODEN_CAULDRON_LEVEL_2 = REGISTRY.register("wooden_cauldron_level_2", () -> new WoodenCauldronLevel2Block());
	public static final RegistryObject<Block> WOODEN_CAULDRON_LEVEL_3 = REGISTRY.register("wooden_cauldron_level_3", () -> new WoodenCauldronLevel3Block());
	public static final RegistryObject<Block> BAIT = REGISTRY.register("bait", () -> new BaitBlock());
	public static final RegistryObject<Block> CAMPFIRE_1 = REGISTRY.register("campfire_1", () -> new Campfire1Block());
	public static final RegistryObject<Block> CAMPFIRE_2 = REGISTRY.register("campfire_2", () -> new Campfire2Block());
	public static final RegistryObject<Block> CAMPFIRE_3 = REGISTRY.register("campfire_3", () -> new Campfire3Block());

	// Start of user code block custom blocks
	// End of user code block custom blocks
	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class BlocksClientSideHandler {
		@SubscribeEvent
		public static void blockColorLoad(RegisterColorHandlersEvent.Block event) {
			WoodenCauldronLevel1Block.blockColorLoad(event);
			WoodenCauldronLevel2Block.blockColorLoad(event);
			WoodenCauldronLevel3Block.blockColorLoad(event);
		}
	}
}