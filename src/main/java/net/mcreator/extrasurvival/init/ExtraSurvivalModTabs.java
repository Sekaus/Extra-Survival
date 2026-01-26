/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.extrasurvival.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.mcreator.extrasurvival.ExtraSurvivalMod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ExtraSurvivalModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExtraSurvivalMod.MODID);
	public static final RegistryObject<CreativeModeTab> EXTRA_SURVIVAL = REGISTRY.register("extra_survival",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.extra_survival.extra_survival")).icon(() -> new ItemStack(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get())).displayItems((parameters, tabData) -> {
				tabData.accept(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get().asItem());
				tabData.accept(ExtraSurvivalModBlocks.BAIT.get().asItem());
				tabData.accept(ExtraSurvivalModItems.CAMPFIRE_LOG.get());
			}).build());

	@SubscribeEvent
	public static void buildTabContentsVanilla(BuildCreativeModeTabContentsEvent tabData) {
		if (tabData.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
			tabData.accept(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get().asItem());
			tabData.accept(ExtraSurvivalModBlocks.BAIT.get().asItem());
		} else if (tabData.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			tabData.accept(ExtraSurvivalModBlocks.BAIT.get().asItem());
		}
	}
}