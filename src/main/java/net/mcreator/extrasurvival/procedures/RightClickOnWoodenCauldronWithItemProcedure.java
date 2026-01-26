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
    private static final ResourceLocation CERAMIC_BUCKET = new ResourceLocation("notreepunching:ceramic_bucket");
    private static final ResourceLocation CERAMIC_BUCKET_WATER = new ResourceLocation("notreepunching:ceramic_bucket_water");

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!isAnyWoodenCauldron(state)) return;

        // Cancel the event so we don't trigger vanilla behavior or swing twice
        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(event.getLevel().isClientSide()));

        if (!event.getLevel().isClientSide()) {
            execute(event.getLevel(), event.getPos(), event.getEntity(), event.getHand());
        }
    }

    public static void execute(LevelAccessor world, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        BlockState state = world.getBlockState(pos);
        
        ResourceLocation itemRL = ForgeRegistries.ITEMS.getKey(heldStack.getItem());
        if (itemRL == null) return;

        String itemID = itemRL.toString();
        boolean isWoodenBucket = itemID.equals("woodenbucket:wooden_bucket");
        boolean isCeramicEmpty = itemRL.equals(CERAMIC_BUCKET);
        boolean isCeramicWater = itemRL.equals(CERAMIC_BUCKET_WATER);

        // DETECT WATER IN HAND
        boolean hasWaterInHand = heldStack.is(Items.WATER_BUCKET) || isCeramicWater || 
            (isWoodenBucket && hasWoodenBucketFluid(heldStack, "minecraft:water"));

        // DETECT EMPTY CONTAINER IN HAND
        boolean isContainerEmpty = heldStack.is(Items.BUCKET) || isCeramicEmpty || 
            (isWoodenBucket && !hasWoodenBucketFluid(heldStack, "minecraft:water"));

        // 1. FILL CAULDRON (Needs Empty Cauldron + Water Bucket)
        if (hasWaterInHand && state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get())) {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get().defaultBlockState(), 3);
            
            ItemStack result = getEmptyContainer(itemID, isWoodenBucket, heldStack, player);
            exchangeItem(player, hand, heldStack, result);
            playSound(world, pos, SoundEvents.BUCKET_EMPTY);
        }

        // 2. EMPTY CAULDRON (Needs Full Cauldron + Empty Bucket)
        else if (isContainerEmpty && state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get())) {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON.get().defaultBlockState(), 3);
            
            ItemStack result = getWaterContainer(itemID, isWoodenBucket, heldStack, player);
            exchangeItem(player, hand, heldStack, result);
            playSound(world, pos, SoundEvents.BUCKET_FILL);
        }

        // 3. BOTTLE INTERACTION (Incremental)
        else if (heldStack.is(Items.GLASS_BOTTLE) && !state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get())) {
            drainOneLevel(world, pos, state);
            ItemStack waterBottle = new ItemStack(Items.POTION);
            waterBottle.getOrCreateTag().putString("Potion", "minecraft:water");
            exchangeItem(player, hand, heldStack, waterBottle);
            playSound(world, pos, SoundEvents.BOTTLE_FILL);
        }
    }

    private static boolean hasWoodenBucketFluid(ItemStack stack, String fluidName) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("Fluid") && 
               fluidName.equals(tag.getCompound("Fluid").getString("FluidName"));
    }

    private static ItemStack getEmptyContainer(String itemID, boolean isWooden, ItemStack held, Player player) {
        if (itemID.equals("minecraft:water_bucket")) return new ItemStack(Items.BUCKET);
        if (itemID.equals(CERAMIC_BUCKET_WATER.toString())) return new ItemStack(ForgeRegistries.ITEMS.getValue(CERAMIC_BUCKET));
        if (isWooden) {
            ItemStack res = held.copy();
            res.removeTagKey("Fluid");
            applyWoodenBucketDamage(player, res);
            return res;
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack getWaterContainer(String itemID, boolean isWooden, ItemStack held, Player player) {
        if (itemID.equals("minecraft:bucket")) return new ItemStack(Items.WATER_BUCKET);
        if (itemID.equals(CERAMIC_BUCKET.toString())) return new ItemStack(ForgeRegistries.ITEMS.getValue(CERAMIC_BUCKET_WATER));
        if (isWooden) {
            ItemStack res = held.copy();
            CompoundTag fluid = new CompoundTag();
            fluid.putString("FluidName", "minecraft:water");
            fluid.putInt("Amount", 1000);
            res.getOrCreateTag().put("Fluid", fluid);
            applyWoodenBucketDamage(player, res);
            return res;
        }
        return ItemStack.EMPTY;
    }

    private static void drainOneLevel(LevelAccessor world, BlockPos pos, BlockState state) {
        if (state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get())) {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2.get().defaultBlockState(), 3);
        } else if (state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2.get())) {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_1.get().defaultBlockState(), 3);
        } else {
            world.setBlock(pos, ExtraSurvivalModBlocks.WOODEN_CAULDRON.get().defaultBlockState(), 3);
        }
    }

    private static void exchangeItem(Player player, InteractionHand hand, ItemStack held, ItemStack result) {
        if (player.getAbilities().instabuild) return;
        
        held.shrink(1);
        if (held.isEmpty()) {
            player.setItemInHand(hand, result);
        } else {
            if (!player.getInventory().add(result)) {
                player.drop(result, false);
            }
        }
    }

    private static void applyWoodenBucketDamage(Player player, ItemStack bucket) {
        if (!player.getAbilities().instabuild && RANDOM.nextBoolean()) {
            bucket.setDamageValue(bucket.getDamageValue() + 1);
        }
    }

    private static boolean isAnyWoodenCauldron(BlockState state) {
        return state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON.get()) ||
               state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_1.get()) ||
               state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_2.get()) ||
               state.is(ExtraSurvivalModBlocks.WOODEN_CAULDRON_LEVEL_3.get());
    }

    private static void playSound(LevelAccessor world, BlockPos pos, net.minecraft.sounds.SoundEvent sound) {
        if (world instanceof Level level) {
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
}