package net.mcreator.extrasurvival.procedures;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.mcreator.extrasurvival.init.ExtraSurvivalModBlocks;

import java.util.Random;

@Mod.EventBusSubscriber
public class RightClickOnWoodenCauldronWithItemProcedure {

    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!isAnyWoodenCauldron(state)) return;

        // Cancel the event so we don't trigger vanilla logic or block placement
        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(event.getLevel().isClientSide()));

        if (!event.getLevel().isClientSide()) {
            execute(event.getLevel(), event.getPos(), (Player) event.getEntity(), event.getHand());
        }
    }

    public static void execute(LevelAccessor world, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        BlockState state = world.getBlockState(pos);
        ResourceLocation itemRL = ForgeRegistries.ITEMS.getKey(heldStack.getItem());
        if (itemRL == null) return;
        String registryName = itemRL.toString();

        // --- IDENTIFICATION ---
        boolean isWoodenBucket = registryName.equals("woodenbucket:wooden_bucket");
        
        // --- FLUID DETECTION ---
        boolean hasWater = false;
        if (heldStack.is(Items.WATER_BUCKET)) {
            hasWater = true;
        } else if (isWoodenBucket && heldStack.hasTag()) {
            CompoundTag nbt = heldStack.getTag();
            if (nbt.contains("Fluid") && nbt.getCompound("Fluid").getString("FluidName").equals("minecraft:water")) hasWater = true;
        }

        boolean isEmptyBucket = heldStack.is(Items.BUCKET) || ((isWoodenBucket) && !hasWater);

        // --- INTERACTION LOGIC ---

        // 1. FILL CAULDRON (Bucket -> Cauldron)
        // Requires: Water Bucket + Cauldron Level 0
        if (hasWater && state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get())) {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get().defaultBlockState(), 3);
            
            ItemStack resultStack = heldStack.copy();
            if (heldStack.is(Items.WATER_BUCKET)) {
                resultStack = new ItemStack(Items.BUCKET);
            } else {
                resultStack.removeTagKey(isWoodenBucket ? "Fluid" : "fluid");
                if (isWoodenBucket) applyWoodenBucketDamage(player, resultStack);
            }
            
            exchangeItem(player, hand, heldStack, resultStack);
            playSound(world, pos, SoundEvents.BUCKET_EMPTY);
        } 
        
        // 2. EMPTY CAULDRON (Cauldron -> Bucket)
        // Requires: Empty Bucket + Cauldron Level 3
        else if (isEmptyBucket && isWoodenCauldronFull(state)) {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON.get().defaultBlockState(), 3);
            
            ItemStack resultStack = heldStack.copy();
            if (heldStack.is(Items.BUCKET)) {
                resultStack = new ItemStack(Items.WATER_BUCKET);
            } else {
                CompoundTag fluidData = new CompoundTag();
                fluidData.putString("FluidName", "minecraft:water");
                fluidData.putInt("Amount", 1000);
                resultStack.getOrCreateTag().put(isWoodenBucket ? "Fluid" : "fluid", fluidData);
                if (isWoodenBucket) applyWoodenBucketDamage(player, resultStack);
            }
            
            exchangeItem(player, hand, heldStack, resultStack);
            playSound(world, pos, SoundEvents.BUCKET_FILL);
        }
        
        // 3. BOTTLE LOGIC (Full Cauldron -> Water Bottle)
        else if (heldStack.is(Items.GLASS_BOTTLE) && isWoodenCauldronFull(state)) {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2.get().defaultBlockState(), 3);
            ItemStack waterBottle = new ItemStack(Items.POTION);
            waterBottle.getOrCreateTag().putString("Potion", "minecraft:water");
            exchangeItem(player, hand, heldStack, waterBottle);
            playSound(world, pos, SoundEvents.BOTTLE_FILL);
        }
    }

    private static void applyWoodenBucketDamage(Player player, ItemStack bucket) {
        if (player.getAbilities().instabuild) return;
        
        // 50% chance to take 1 damage (Averages to 0.5 durability loss per use)
        if (RANDOM.nextBoolean()) {
            bucket.setDamageValue(bucket.getDamageValue() + 1);
        }
    }

    private static void exchangeItem(Player player, InteractionHand hand, ItemStack held, ItemStack result) {
        if (player.getAbilities().instabuild) return;

        // Check if the item broke (Damage exceeds max durability)
        if (result.isDamageableItem() && result.getDamageValue() >= result.getMaxDamage()) {
            held.shrink(1);
            player.playSound(SoundEvents.ITEM_BREAK, 1.0F, 1.0F);
            // Result is now empty, so we don't set it in hand unless held is truly empty
            if (held.isEmpty()) player.setItemInHand(hand, ItemStack.EMPTY);
        } else {
            held.shrink(1);
            if (held.isEmpty()) {
                player.setItemInHand(hand, result);
            } else {
                if (!player.getInventory().add(result)) {
                    player.drop(result, false);
                }
            }
        }
    }

    private static boolean isAnyWoodenCauldron(BlockState state) {
        return state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get()) 
            || state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_1.get()) 
            || state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2.get())
            || state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get());
    }

    private static boolean isWoodenCauldronFull(BlockState state) {
        return state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get());
    }

    private static void playSound(LevelAccessor world, BlockPos pos, net.minecraft.sounds.SoundEvent sound) {
        if (world instanceof Level _level) {
            _level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
}