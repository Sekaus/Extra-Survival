/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.extrasurvival.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;

import net.mcreator.extrasurvival.item.CampfireLogItem;
import net.mcreator.extrasurvival.ExtraSurvivalMod;

public class ExtraSurvivalModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, ExtraSurvivalMod.MODID);
	public static final RegistryObject<Item> WOODEN_CAULDRON = block(ExtraSurvivalModBlocks.WOODEN_CAULDRON);
	public static final RegistryObject<Item> BAIT = block(ExtraSurvivalModBlocks.BAIT);
	public static final RegistryObject<Item> CAMPFIRE_1 = block(ExtraSurvivalModBlocks.CAMPFIRE_1);
	public static final RegistryObject<Item> CAMPFIRE_2 = block(ExtraSurvivalModBlocks.CAMPFIRE_2);
	public static final RegistryObject<Item> CAMPFIRE_3 = block(ExtraSurvivalModBlocks.CAMPFIRE_3);
	public static final RegistryObject<Item> CAMPFIRE_LOG = REGISTRY.register("campfire_log", () -> new CampfireLogItem());

	// Start of user code block custom items
	// End of user code block custom items
	private static RegistryObject<Item> block(RegistryObject<Block> block) {
		return block(block, new Item.Properties());
	}

	private static RegistryObject<Item> block(RegistryObject<Block> block, Item.Properties properties) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
	}
}