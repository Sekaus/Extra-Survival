package net.mcreator.extrasurvival.ai;

import net.mcreator.extrasurvival.util.BEInventoryReflect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class TemptByBaitGoal extends Goal {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<EntityType<?>, Predicate<ItemStack>> FOOD_CACHE = new ConcurrentHashMap<>();
    private static final Predicate<ItemStack> NO_FOOD_PREDICATE = stack -> false;

    private final PathfinderMob mob;
    private final double speed;
    private final int radius;
    private final int searchCooldown;
    private int tickCounter = 0;

    private BlockPos baitPos;
    private Predicate<ItemStack> foodPredicate;

    public TemptByBaitGoal(PathfinderMob mob, double speed, int radius, int searchCooldown) {
        this.mob = mob;
        this.speed = speed;
        this.radius = radius;
        this.searchCooldown = searchCooldown;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        this.foodPredicate = getMobFoodPredicate(mob);
    }
    
    @Override
	public boolean canUse() {
	    this.tickCounter++;
	    if (this.tickCounter < this.searchCooldown) {
	        return this.baitPos != null && isValidBait(this.baitPos);
	    }
	    this.tickCounter = 0;
	    
	    this.baitPos = findBait();
	    
	    if (this.baitPos != null) {
	        // Log when the goal is ready to be used
	        LOGGER.info("[TemptByBaitGoal] CanUse() returned true. Found bait at: {}", this.baitPos);
	        return true;
	    } else {
	        // Log when no bait is found
	        LOGGER.debug("[TemptByBaitGoal] CanUse() returned false. No bait found.");
	        return false;
	    }
	}

    @Override
    public boolean canContinueToUse() {
        if (this.baitPos == null || !isValidBait(this.baitPos)) {
            return false;
        }
        
        double distSq = mob.distanceToSqr(baitPos.getX() + 0.5, baitPos.getY() + 0.5, baitPos.getZ() + 0.5);
        return distSq < (radius * radius) && distSq > 1.5;
    }

    @Override
    public void start() {
        if (this.baitPos != null) {
            mob.getNavigation().moveTo(baitPos.getX() + 0.5, baitPos.getY(), baitPos.getZ() + 0.5, speed);
        }
    }

    @Override
	public void tick() {
	    if (this.baitPos == null) {
	        return;
	    }
	
	    mob.getLookControl().setLookAt(baitPos.getX() + 0.5, baitPos.getY() + 0.5, baitPos.getZ() + 0.5, 30.0F, 30.0F);
	
	    // Check if the mob's navigation has finished or if it's currently stuck.
	    // If so, force it to re-evaluate the path.
	    if (mob.getNavigation().isDone() || mob.horizontalCollision) {
	        // Create a new path to the bait block.
	        Path path = mob.getNavigation().createPath(baitPos, 0);
	
	        if (path != null) {
	            // A valid path was found, so move to the end of the path.
	            mob.getNavigation().moveTo(path, speed);
	        } else {
	            // No valid path was found, so we need to try to find a new path around the obstacle.
	            mob.getNavigation().moveTo(baitPos.getX() + 0.5, baitPos.getY() + 0.5, baitPos.getZ() + 0.5, speed);
	        }
	    }
	}

    @Override
    public void stop() {
        this.baitPos = null;
        mob.getNavigation().stop();
    }

    private BlockPos findBait() {
        if (this.foodPredicate == null || this.foodPredicate == NO_FOOD_PREDICATE) {
            return null;
        }

        Level level = mob.level();
        BlockPos mobPos = mob.blockPosition();
        double closestDistSq = Double.MAX_VALUE;
        BlockPos foundPos = null;

        for (BlockPos pos : BlockPos.betweenClosed(
                mobPos.offset(-radius, -4, -radius),
                mobPos.offset(radius, 4, radius))) {
            
            double distSq = mob.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (distSq < closestDistSq && isValidBait(pos)) {
                closestDistSq = distSq;
                foundPos = pos.immutable();
            }
        }
        return foundPos;
    }

    private boolean isValidBait(BlockPos pos) {
        Level level = mob.level();
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return false;
        }
        Optional<NonNullList<ItemStack>> items = BEInventoryReflect.getItems(be);
        return items.map(list -> list.stream().anyMatch(this.foodPredicate)).orElse(false);
    }
    
	private Predicate<ItemStack> getMobFoodPredicate(PathfinderMob mob) {
	    EntityType<?> type = mob.getType();
	    Predicate<ItemStack> cached = FOOD_CACHE.get(type);
	    if (cached != null) {
	        return cached;
	    }
	
	    Predicate<ItemStack> result = NO_FOOD_PREDICATE;
	
	    try {
	        Collection<?> goals = mob.goalSelector.getAvailableGoals();
	        for (Object wrappedGoal : goals) {
	            Goal goal = null;
	            // Get the underlying Goal instance
	            try {
	                // Common method for getting the goal from the wrapper class
	                goal = (Goal) wrappedGoal.getClass().getMethod("getGoal").invoke(wrappedGoal);
	            } catch (Exception e) {
	                // Fallback: Find any field that is an instance of Goal
	                for (Field field : wrappedGoal.getClass().getDeclaredFields()) {
	                    field.setAccessible(true);
	                    if (Goal.class.isAssignableFrom(field.getType())) {
	                        goal = (Goal) field.get(wrappedGoal);
	                        break;
	                    }
	                }
	            }
	
	            if (goal != null) {
	                // Now, inspect the goal itself for an Ingredient field
	                for (Field field : goal.getClass().getDeclaredFields()) {
	                    if (Ingredient.class.isAssignableFrom(field.getType())) {
	                        field.setAccessible(true);
	                        Ingredient ingredient = (Ingredient) field.get(goal);
	                        if (ingredient != null) {
	                            result = ingredient::test;
	                            LOGGER.info("[TemptByBaitGoal] Successfully found and cached ingredient for {}", type.toString());
	                            break;
	                        }
	                    }
	                }
	            }
	
	            if (result != NO_FOOD_PREDICATE) {
	                break;
	            }
	        }
	    } catch (Throwable t) {
	        LOGGER.error("[TemptByBaitGoal] Critical error during reflection for {}: {}", type.toString(), t.toString());
	    }
	
	    FOOD_CACHE.put(type, result);
	    return result;
	}
}